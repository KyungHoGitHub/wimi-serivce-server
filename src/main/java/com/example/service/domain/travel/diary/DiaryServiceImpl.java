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
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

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
        List<String> uploadedUrls = new ArrayList<>();

        try {
            // 2. 이미지 업로드 (템플릿에 없는 섹션의 이미지는 업로드하지 않음)
            String mainImageUrl  = upload(requestDTO.getMainImage(), uploadedUrls);
            String subImageUrl   = template.hasSub()   ? upload(requestDTO.getSubImage(), uploadedUrls)   : null;
            String thirdImageUrl = template.hasThird() ? upload(requestDTO.getThirdImage(), uploadedUrls) : null;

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

            // 4. 저장 후 ID 반환
            return diaryRepository.save(diary).getId();
        } catch (RuntimeException e) {
            // 업로드 이후 실패하면 이미 올린 이미지를 정리
            deleteQuietly(uploadedUrls);
            throw e;
        }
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
        // 존재 여부와 소유자를 한 번에 확인 (남의 다이어리도 404로 응답해 존재 여부를 숨김)
        Diary diary = diaryRepository.findByIdAndCreatedBy(diaryId, userId)
                .orElseThrow(() -> new DiaryNotFoundException(diaryId));
        return DiaryResponseDTO.from(diary);
    }

    /** 노출 중인 지역에 속한 노출 중인 장소를 찾는다. 없거나 조합이 맞지 않으면 404. */
    private Place findActivePlace(String regionCode, String placeCode) {
        return placeRepository
                .findByCodeAndIsActiveTrueAndRegion_CodeAndRegion_IsActiveTrue(placeCode, regionCode)
                .orElseThrow(() -> new PlaceNotFoundException(regionCode, placeCode));
    }

    /** 파일이 있을 때만 업로드하고 URL을 반환한다. */
    private String upload(MultipartFile file, List<String> uploadedUrls) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String url = s3Serivce.upload(file, S3_DIR);
        uploadedUrls.add(url);
        return url;
    }

    private void deleteQuietly(List<String> urls) {
        urls.forEach(url -> {
            try {
                s3Serivce.delete(url);
            } catch (Exception ex) {
                log.error("S3 이미지 삭제 실패 (다이어리 등록 롤백): url={}", url, ex);
            }
        });
    }
}
