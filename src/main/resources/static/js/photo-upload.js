/*
 * 맛있을지도 - 사진 업로드 미리보기
 *
 * 파일을 고르면 서버에 보내기 전에 화면에 작은 미리보기를 보여주고,
 * 장수/용량이 넘치면 바로 경고해요. (최종 검사는 서버가 하니까, 여기는 "편의 기능")
 */

const MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB. application.yml 의 max-file-size 와 맞춰 두기

function initPhotoPreview() {
    const input = document.getElementById('images');
    const preview = document.getElementById('image-preview');
    if (!input || !preview) return; // 사진 칸이 없는 화면이면 아무것도 안 함

    // data-max="5" → input.dataset.max === "5" (문자열이라 Number 로 변환)
    const max = Number(input.dataset.max || 5);

    input.addEventListener('change', () => {
        preview.innerHTML = ''; // 다시 고르면 이전 미리보기 지우기
        const files = Array.from(input.files); // FileList 는 배열이 아니라서 변환

        // 1) 장수 검사
        if (files.length > max) {
            alertAndReset(`사진은 ${max}장까지 더 올릴 수 있어요. (지금 ${files.length}장 선택)`);
            return;
        }
        // 2) 용량 검사
        const tooBig = files.find(f => f.size > MAX_FILE_SIZE);
        if (tooBig) {
            alertAndReset(`"${tooBig.name}" 이(가) 10MB 를 넘어요.`);
            return;
        }

        // 3) 미리보기 그리기
        files.forEach(file => {
            const img = document.createElement('img');
            // createObjectURL : 내 컴퓨터의 파일을 서버에 올리지 않고 브라우저에서 바로 보여주는 임시 주소
            img.src = URL.createObjectURL(file);
            // 다 그려졌으면 임시 주소를 해제해서 메모리 정리
            img.onload = () => URL.revokeObjectURL(img.src);
            img.alt = file.name;
            preview.appendChild(img);
        });
    });

    function alertAndReset(message) {
        alert(message);
        input.value = ''; // 선택 취소 → 잘못된 파일이 그대로 전송되지 않게
    }
}