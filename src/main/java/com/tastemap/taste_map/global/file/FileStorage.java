package com.tastemap.taste_map.global.file;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
public class FileStorage {

    public static final String URL_PREFIX = "/uploads/";

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final Path rootDir;

    public FileStorage(@Value("${file.upload-dir}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootDir);
        } catch (IOException e) {
            throw new UncheckedIOException("업로드 폴더를 만들 수 없습니다: " + rootDir, e);
        }
        log.info("업로드 폴더: {}", rootDir);
    }

    public Path getRootDir() {
        return rootDir;
    }

    /**
     * 저장하기 전에 사진이 맞는지 검사. 문제가 있으면 InvalidImageException.
     * 여러 장을 올릴 때 "전부 검사 → 전부 저장" 순서로 쓰려고 store 와 분리했어요.
     * (3장 중 3번째가 이상한 파일이면, 앞의 2장도 저장하지 않고 바로 멈추기 위해)
     */
    public void validate(MultipartFile file) {
        String ext = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new InvalidImageException("jpg, png, gif, webp 사진만 올릴 수 있어요. (" + file.getOriginalFilename() + ")");
        }
        // Content-Type 은 브라우저가 알려 주는 값이라 100% 믿을 순 없지만, 한 번 더 거르는 용도
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidImageException("사진 파일이 아니에요. (" + file.getOriginalFilename() + ")");
        }
    }

    /**
     * 파일을 subDir 폴더에 저장하고, DB 에 넣을 상대 경로를 돌려줘요.
     * 예) store(file, "places") → "places/1b2c3d4e-....jpg"
     */
    public String store(MultipartFile file, String subDir) {
        // 저장 이름은 UUID(무작위 고유값)로 새로 지어요. 원래 이름을 그대로 쓰면
        //   1) 다른 사람이 같은 이름(IMG_0001.jpg)을 올렸을 때 덮어써지고
        //   2) "../../etc/passwd" 같은 이름으로 다른 폴더에 쓰려는 공격(경로 조작)에 노출돼요.
        //   3) 주소를 추측해서 남의 사진을 열어 보기도 어려워져요.
        String storedName = UUID.randomUUID() + "." + extractExtension(file.getOriginalFilename());
        String relativePath = subDir + "/" + storedName;
        Path target = rootDir.resolve(relativePath).normalize();

        try {
            Files.createDirectories(target.getParent()); // places/ 폴더가 없으면 생성
            file.transferTo(target);                      // 임시 파일 → 실제 위치로 저장
        } catch (IOException e) {
            throw new UncheckedIOException("파일 저장에 실패했습니다.", e);
        }
        return relativePath;
    }

    /** 상대 경로로 파일 삭제. 파일이 없거나 실패해도 예외를 던지지 않고 로그만 남겨요. */
    public void delete(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return;

        Path target = rootDir.resolve(relativePath).normalize();
        // 안전장치: 계산된 경로가 업로드 폴더 밖이면 지우지 않음
        if (!target.startsWith(rootDir)) return;

        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            // 파일 하나 못 지웠다고 맛집 삭제 전체를 실패시킬 필요는 없어서 로그만
            log.warn("파일 삭제 실패: {}", target, e);
        }
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

}

