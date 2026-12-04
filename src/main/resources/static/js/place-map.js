/*
 * 맛있을지도 - 카카오 지도 공통 스크립트
 *
 * 화면마다 필요한 지도 기능을 함수 하나씩으로 나눠 두었어요.
 *   - initPlacePicker() : 등록/수정 화면. 검색하거나 지도를 클릭해서 위치 고르기
 *   - initDetailMap()   : 상세 화면. 맛집 위치 하나 보여주기
 *   - initPlacesMap()   : 메인 화면. 내 맛집 전체를 마커로 보여주기
 *
 * 모든 함수는 반드시 kakao.maps.load(...) 콜백 안에서 호출해야 해요.
 * (SDK를 autoload=false 로 불러오기 때문에, load가 끝나기 전엔 kakao.maps.Map 등이 아직 없어요.)
 */

// 좌표가 없을 때 보여줄 기본 위치: 서울시청
// kakao.maps.LatLng(위도, 경도) 순서라는 점 주의!
const DEFAULT_CENTER = { lat: 37.5665, lng: 126.9780 };

/* ------------------------------------------------------------------
 * 1) 등록/수정 화면: 위치 선택기
 * ------------------------------------------------------------------ */
function initPlacePicker() {
    const mapEl = document.getElementById('picker-map');
    if (!mapEl) return;

    // th:field="*{...}" 가 만들어 준 input 들. id 가 필드 이름과 같아요.
    const nameInput = document.getElementById('name');
    const addressInput = document.getElementById('address');
    const latInput = document.getElementById('latitude');
    const lngInput = document.getElementById('longitude');

    // 검색용 입력칸(서버로 보내지 않는 칸)과 결과 목록
    const keywordInput = document.getElementById('place-keyword');
    const searchBtn = document.getElementById('place-search-btn');
    const resultList = document.getElementById('place-search-results');
    const form = mapEl.closest('form');

    // services 라이브러리(libraries=services)가 있어야 쓸 수 있는 객체들
    const geocoder = new kakao.maps.services.Geocoder(); // 주소 <-> 좌표 변환
    const placeSearch = new kakao.maps.services.Places(); // 키워드(가게 이름)로 장소 검색
    const Status = kakao.maps.services.Status;

    // 수정 화면이거나, 등록 중 검증 실패로 폼이 다시 그려진 경우엔 좌표가 이미 들어 있어요.
    const hasCoord = latInput.value !== '' && lngInput.value !== '';
    const center = hasCoord
        ? new kakao.maps.LatLng(Number(latInput.value), Number(lngInput.value))
        : new kakao.maps.LatLng(DEFAULT_CENTER.lat, DEFAULT_CENTER.lng);

    const map = new kakao.maps.Map(mapEl, { center: center, level: hasCoord ? 3 : 5 });

    // 마커는 하나만 만들어 두고 위치만 옮겨요. 좌표가 없으면 아직 지도에 올리지 않아요.
    const marker = new kakao.maps.Marker({ position: center });
    if (hasCoord) marker.setMap(map);

    /** 선택한 위치를 숨은 input 에 저장하고 마커를 옮긴다 */
    function setCoord(latLng) {
        latInput.value = latLng.getLat();
        lngInput.value = latLng.getLng();
        marker.setPosition(latLng);
        marker.setMap(map);
        map.panTo(latLng);
    }

    /** 좌표를 지운다 (주소를 손으로 고쳤을 때 예전 좌표가 남지 않게) */
    function clearCoord() {
        latInput.value = '';
        lngInput.value = '';
        marker.setMap(null);
    }

    // (A) 지도를 클릭하면: 그 자리를 선택하고, 좌표 -> 주소로 바꿔서 주소칸을 채워 준다
    kakao.maps.event.addListener(map, 'click', function (mouseEvent) {
        const latLng = mouseEvent.latLng;
        setCoord(latLng);

        // coord2Address 는 (경도 x, 위도 y) 순서! LatLng 와 반대라 헷갈리기 쉬워요.
        geocoder.coord2Address(latLng.getLng(), latLng.getLat(), function (result, status) {
            if (status !== Status.OK) return;
            const r = result[0];
            // 도로명 주소가 없는 곳(산, 공터 등)도 있어서 지번 주소로 대체
            addressInput.value = r.road_address ? r.road_address.address_name : r.address.address_name;
        });
    });

    // (B) 키워드 검색: "을지로 노가리" 처럼 가게 이름으로 찾기
    function search() {
        const keyword = keywordInput.value.trim();
        if (!keyword) return;

        placeSearch.keywordSearch(keyword, function (data, status) {
            resultList.replaceChildren(); // 이전 결과 지우기

            if (status === Status.ZERO_RESULT) {
                const li = document.createElement('li');
                li.className = 'empty-result';
                li.textContent = '검색 결과가 없어요. 지도를 직접 클릭해도 돼요.';
                resultList.appendChild(li);
                return;
            }
            if (status !== Status.OK) return;

            data.slice(0, 5).forEach(function (p) {
                // innerHTML 로 문자열을 끼워 넣지 않고 textContent 를 써요.
                // 가게 이름에 <script> 같은 문자가 섞여 있어도 글자로만 보여서 안전해요(XSS 방지).
                const btn = document.createElement('button');
                btn.type = 'button'; // 기본값 submit 이면 누르는 순간 폼이 제출돼 버려요
                const strong = document.createElement('strong');
                strong.textContent = p.place_name;
                const span = document.createElement('span');
                span.textContent = p.road_address_name || p.address_name;
                btn.append(strong, span);

                btn.addEventListener('click', function () {
                    if (!nameInput.value.trim()) nameInput.value = p.place_name; // 이름이 비어 있을 때만 채움
                    addressInput.value = p.road_address_name || p.address_name;
                    // 검색 결과의 x 는 경도, y 는 위도 (문자열이라 숫자로 변환)
                    setCoord(new kakao.maps.LatLng(Number(p.y), Number(p.x)));
                    resultList.replaceChildren();
                });

                const li = document.createElement('li');
                li.appendChild(btn);
                resultList.appendChild(li);
            });
        });
    }

    searchBtn.addEventListener('click', search);
    keywordInput.addEventListener('keydown', function (e) {
        // 검색칸에서 Enter 를 치면 폼 전체가 제출되는 걸 막고 검색만 한다
        if (e.key === 'Enter') {
            e.preventDefault();
            search();
        }
    });

    // (C) 주소를 손으로 고치면 예전 좌표는 더 이상 맞지 않으니 지운다
    addressInput.addEventListener('input', clearCoord);

    // (D) 제출할 때 좌표가 비어 있으면, 입력한 주소로 좌표를 한 번 찾아보고 제출
    form.addEventListener('submit', function (e) {
        if (latInput.value !== '' || addressInput.value.trim() === '') return; // 그냥 제출

        e.preventDefault(); // 좌표를 찾을 때까지 잠깐 멈춤
        geocoder.addressSearch(addressInput.value.trim(), function (result, status) {
            if (status === Status.OK) {
                latInput.value = result[0].y; // y = 위도
                lngInput.value = result[0].x; // x = 경도
            }
            // 못 찾아도 저장은 한다(지도에만 안 나올 뿐).
            // form.submit() 은 submit 이벤트를 다시 발생시키지 않아서 무한 반복되지 않아요.
            form.submit();
        });
    });
}

/* ------------------------------------------------------------------
 * 2) 상세 화면: 맛집 위치 하나 보여주기
 * ------------------------------------------------------------------ */
function initDetailMap() {
    const el = document.getElementById('detail-map');
    if (!el) return; // 좌표 없는 맛집이면 템플릿에서 div 자체를 안 그려요

    // th:data-lat 으로 넣어 둔 값은 el.dataset.lat 으로 읽어요 (문자열)
    const position = new kakao.maps.LatLng(Number(el.dataset.lat), Number(el.dataset.lng));
    const map = new kakao.maps.Map(el, { center: position, level: 3 });
    new kakao.maps.Marker({ map: map, position: position });
}

/* ------------------------------------------------------------------
 * 3) 메인 화면: 내 맛집 전체를 마커로
 *    - 카드(<a class="card">)에 붙여 둔 data-lat/data-lng 를 읽어서 마커를 만든다
 * ------------------------------------------------------------------ */
function initPlacesMap() {
    const el = document.getElementById('places-map');
    if (!el) return;

    const map = new kakao.maps.Map(el, {
        center: new kakao.maps.LatLng(DEFAULT_CENTER.lat, DEFAULT_CENTER.lng),
        level: 7
    });

    // 좌표가 있는 카드만 고른다 (좌표 없는 맛집은 지도에서 제외)
    const cards = document.querySelectorAll('.card[data-lat][data-lng]');
    if (cards.length === 0) return;

    const bounds = new kakao.maps.LatLngBounds(); // 모든 마커가 다 보이는 영역 계산용
    const infoWindow = new kakao.maps.InfoWindow({ removable: true }); // 말풍선은 하나만 재사용

    cards.forEach(function (card) {
        const position = new kakao.maps.LatLng(Number(card.dataset.lat), Number(card.dataset.lng));
        const name = card.querySelector('h3').textContent;
        const marker = new kakao.maps.Marker({ map: map, position: position, title: name });
        bounds.extend(position);

        // 말풍선 내용도 DOM 으로 만든다 (XSS 방지). 이름을 누르면 상세 페이지로 이동.
        const content = document.createElement('div');
        content.className = 'map-info';
        const link = document.createElement('a');
        link.href = card.href;
        link.textContent = name;
        content.appendChild(link);

        kakao.maps.event.addListener(marker, 'click', function () {
            infoWindow.setContent(content);
            infoWindow.open(map, marker);
        });
    });

    if (cards.length === 1) {
        // 하나뿐이면 setBounds 가 최대로 확대해 버려서, 적당한 레벨로 직접 맞춘다
        map.setCenter(bounds.getSouthWest());
        map.setLevel(4);
    } else {
        map.setBounds(bounds);
    }
}