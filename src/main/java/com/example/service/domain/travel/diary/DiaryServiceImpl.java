package com.example.service.domain.travel.diary;

import com.example.service.common.exception.DiaryNotFoundException;
import com.example.service.common.exception.PlaceNotFoundException;
import com.example.service.common.response.SliceResponse;
import com.example.service.domain.s3.S3Serivce;
import com.example.service.domain.travel.place.Place;
import com.example.service.domain.travel.place.PlaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiaryServiceImpl implements DiaryService{
    private static final String S3_DIR = "diary";
    private static final int MAX_PAGE_SIZE = 50;

    private final DiaryRepository diaryRepository;
    private final PlaceRepository placeRepository;
    private final S3Serivce s3Serivce;

    @Override
    @Transactional
    public Long createDiary(String regionCode, String placeCode, DiaryRequestDTO requestDTO, String userId) {
        // 1. 해당 지역에 속한 노출 중인 장소인지 확인 (업로드 전에 검증)
        Place place = findActivePlace(regionCode, placeCode);

        Template template = requestDTO.getTemplate();
        S3Changes s3 = registerS3Cleanup();

        // 2. 이미지 업로드 (템플릿에 없는 섹션의 이미지는 업로드하지 않음)
        String mainImageUrl  = upload(requestDTO.getMainImage(), s3);
        String subImageUrl   = template.hasSub()   ? upload(requestDTO.getSubImage(), s3)   : null;
        String thirdImageUrl = template.hasThird() ? upload(requestDTO.getThirdImage(), s3) : null;

        // 3. 엔티티 생성 (날짜·템플릿 검증, 템플릿에 없는 섹션 제거는 엔티티가 처리)
        Diary diary = Diary.builder()
                .createdBy(userId)
                .place(place)
                .title(requestDTO.getTitle())
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .template(template)
                .mainImageUrl(mainImageUrl)
                .mainContent(requestDTO.getMainContent())
                .subImageUrl(subImageUrl)
                .subContent(requestDTO.getSubContent())
                .thirdImageUrl(thirdImageUrl)
                .thirdContent(requestDTO.getThirdContent())
                .build();

        // 4. 저장 후 ID 반환 (실패해 롤백되면 업로드한 이미지는 자동 정리)
        return diaryRepository.save(diary).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public SliceResponse<DiarySummaryResponseDTO> getDiaryList(String regionCode, String placeCode, String userId,
                                                              int page, int size) {
        Place place = findActivePlace(regionCode, placeCode);

        // 최신 작성순, 같은 시각이면 ID 역순으로 순서를 고정
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));

        Slice<Diary> slice = diaryRepository.findByPlaceAndCreatedBy(place, userId, pageable);

        List<DiarySummaryResponseDTO> content = slice.getContent().stream()
                .map(DiarySummaryResponseDTO::from)
                .toList();

        return new SliceResponse<>(content, slice.hasNext());
    }

    @Override
    @Transactional(readOnly = true)
    public DiaryResponseDTO getDiary(Long diaryId, String userId) {
        return DiaryResponseDTO.from(findOwnDiary(diaryId, userId));
    }

    @Override
    @Transactional
    public DiaryResponseDTO updateDiary(Long diaryId, DiaryUpdateRequestDTO requestDTO, String userId) {
        // 1. 본인 다이어리 조회 (없거나 남의 것이면 404)
        Diary diary = findOwnDiary(diaryId, userId);

        Template template = requestDTO.getTemplate();
        S3Changes s3 = registerS3Cleanup();

        // 2. 섹션별 이미지 결정: 새 파일 → 교체 / remove=true → 삭제 / 그 외 → 유지
        //    템플릿에서 빠진 섹션의 기존 이미지는 삭제 대상
        String mainImageUrl = resolveImage(diary.getMainImageUrl(), requestDTO.getMainImage(),
                requestDTO.isRemoveMainImage(), true, s3);
        String subImageUrl = resolveImage(diary.getSubImageUrl(), requestDTO.getSubImage(),
                requestDTO.isRemoveSubImage(), template.hasSub(), s3);
        String thirdImageUrl = resolveImage(diary.getThirdImageUrl(), requestDTO.getThirdImage(),
                requestDTO.isRemoveThirdImage(), template.hasThird(), s3);

        // 3. 엔티티 수정 (날짜·템플릿 검증, 템플릿 밖 섹션 비우기는 엔티티가 처리)
        diary.update(requestDTO.getTitle(), requestDTO.getStartDate(), requestDTO.getEndDate(), template,
                mainImageUrl, requestDTO.getMainContent(),
                subImageUrl, requestDTO.getSubContent(),
                thirdImageUrl, requestDTO.getThirdContent());

        // 4. updatedAt 반영을 위해 flush 후 응답 생성
        //    커밋되면 교체·삭제된 기존 이미지를, 롤백되면 새로 올린 이미지를 S3에서 정리
        diaryRepository.flush();
        return DiaryResponseDTO.from(diary);
    }

    @Override
    @Transactional
    public void deleteDiary(Long diaryId, String userId) {
        // 1. 본인 다이어리 조회 (없거나 남의 것이면 404)
        Diary diary = findOwnDiary(diaryId, userId);

        // 2. 커밋 후 삭제할 이미지 등록
        S3Changes s3 = registerS3Cleanup();
        Stream.of(diary.getMainImageUrl(), diary.getSubImageUrl(), diary.getThirdImageUrl())
                .filter(Objects::nonNull)
                .forEach(s3.deleteAfterCommit::add);

        // 3. 다이어리 삭제
        diaryRepository.delete(diary);
    }

    /** 본인 다이어리를 장소·지역과 함께 조회한다. 없거나 남의 것이면 404 (존재 여부를 숨김). */
    private Diary findOwnDiary(Long diaryId, String userId) {
        return diaryRepository.findByIdAndCreatedBy(diaryId, userId)
                .orElseThrow(() -> new DiaryNotFoundException(diaryId));
    }

    /** 노출 중인 지역에 속한 노출 중인 장소를 찾는다. 없거나 조합이 맞지 않으면 404. */
    private Place findActivePlace(String regionCode, String placeCode) {
        return placeRepository
                .findByCodeAndIsActiveTrueAndRegion_CodeAndRegion_IsActiveTrue(placeCode, regionCode)
                .orElseThrow(() -> new PlaceNotFoundException(regionCode, placeCode));
    }

    /**
     * 수정 시 섹션 이미지의 최종 URL을 결정한다.
     * 기존 이미지가 교체·삭제되거나 섹션이 템플릿에서 빠지면 커밋 후 삭제 대상으로 등록한다.
     */
    private String resolveImage(String currentUrl, MultipartFile newFile, boolean remove,
                                boolean sectionEnabled, S3Changes s3) {
        if (!sectionEnabled) {
            markForDeletion(currentUrl, s3);
            return null;
        }
        if (hasFile(newFile)) {
            String newUrl = upload(newFile, s3);
            markForDeletion(currentUrl, s3);
            return newUrl;
        }
        if (remove) {
            markForDeletion(currentUrl, s3);
            return null;
        }
        return currentUrl;
    }

    private void markForDeletion(String url, S3Changes s3) {
        if (url != null) {
            s3.deleteAfterCommit.add(url);
        }
    }

    private boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    /** 파일이 있을 때만 업로드하고 URL을 반환한다. (롤백 시 정리 대상으로 등록) */
    private String upload(MultipartFile file, S3Changes s3) {
        if (!hasFile(file)) {
            return null;
        }
        String url = s3Serivce.upload(file, S3_DIR);
        s3.uploaded.add(url);
        return url;
    }

    /**
     * 현재 트랜잭션 결과에 맞춰 S3를 정리하도록 등록한다.
     * - 커밋: deleteAfterCommit(교체·삭제된 기존 이미지) 삭제
     * - 롤백: uploaded(이번 요청에서 새로 올린 이미지) 삭제
     * S3 삭제 실패는 로그만 남기고 요청 결과에는 영향을 주지 않는다.
     */
    private S3Changes registerS3Cleanup() {
        S3Changes s3 = new S3Changes();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deleteQuietly(s3.deleteAfterCommit, "커밋 후 기존 이미지 정리");
            }

            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    deleteQuietly(s3.uploaded, "롤백 후 신규 업로드 정리");
                }
            }
        });
        return s3;
    }

    private void deleteQuietly(List<String> urls, String reason) {
        urls.forEach(url -> {
            try {
                s3Serivce.delete(url);
            } catch (Exception ex) {
                log.error("S3 이미지 삭제 실패 ({}): url={}", reason, url, ex);
            }
        });
    }

    /** 한 요청에서 발생한 S3 변경 목록 */
    private static class S3Changes {
        final List<String> uploaded = new ArrayList<>();
        final List<String> deleteAfterCommit = new ArrayList<>();
    }
}
