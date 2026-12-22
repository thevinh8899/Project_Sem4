/* TechZone UI enhancements. Button markup comes from actual Mantine SSR templates;
 the native button elements retain their existing onclick, form type, IDs and disabled state. */
function uiIcon(name) {
    return window.TechZoneMantineTemplates?.icons[name] || ''
}
function enhanceMantine(root) {
    const templates = window.TechZoneMantineTemplates?.buttons;
    if (!root?.querySelectorAll || !templates)
        return;
    for (const element of root.querySelectorAll('button.btn, a.btn, button.nav-tab, button.ui-icon-button')) {
        if (element.dataset.uiEnhanced)
            continue;
        const c = element.classList;
        const style = c.contains('banner-white') ? 'white' : c.contains('banner-glass') ? 'glass' : c.contains('nav-tab') ? (c.contains('active') ? 'navActive' : 'nav') : c.contains('danger') ? 'danger' : c.contains('secondary') ? 'secondary' : c.contains('outline') || c.contains('ui-icon-button') ? 'outline' : 'primary';
        const size = c.contains('small') ? 'xs' : c.contains('banner-action') ? 'md' : 'sm';
        const t = document.createElement('template');
        t.innerHTML = templates[style + '-' + size];
        const template = t.content.firstElementChild;
        if (!template)
            continue;
        // Copy only styling attributes, not type: implicit form submit buttons stay submit buttons.
        for (const name of template.classList)
            element.classList.add(name);
        for (const attribute of template.attributes) {
            if (attribute.name === 'style')
                element.style.cssText += ';' + attribute.value;
            else if (attribute.name.startsWith('data-'))
                element.setAttribute(attribute.name, attribute.value);
        }
        if (c.contains('full'))
            element.setAttribute('data-block', 'true');
        const inner = template.querySelector('.mantine-Button-inner');
        const label = inner.querySelector('.mantine-Button-label');
        label.replaceChildren(...element.childNodes);
        element.replaceChildren(inner);
        element.dataset.uiEnhanced = 'true';
    }
}
const bannerSlides = [
    {theme: 'apple', tag: 'APPLE', title: 'iPhone 16 Pro Max', description: 'Titan cao cấp. Hiệu năng A18 Pro. Trải nghiệm công nghệ trong từng khoảnh khắc.', product: 1, art: [9, 1], cta: 'Xem iPhone 16 Pro Max', action: 'detail(1)', more: 'Khám phá iPhone', moreAction: "browseBanner('Apple','')"},
    {theme: 'galaxy', tag: 'SAMSUNG', title: 'Galaxy thế hệ mới', description: 'Từ Galaxy S24 Ultra đến dòng điện thoại gập. Tìm chiếc Galaxy phù hợp với bạn.', product: 2, art: [11, 2], cta: 'Xem Galaxy S24 Ultra', action: 'detail(2)', more: 'Khám phá Samsung', moreAction: "browseBanner('Samsung','')"},
    {theme: 'accessories', tag: 'PHỤ KIỆN', title: 'Kết nối không giới hạn', description: 'Tai nghe, sạc nhanh, pin dự phòng và phụ kiện cho thiết bị mỗi ngày.', product: null, art: [17, 5], cta: 'Mua sắm phụ kiện', action: "browseBanner('','Phụ kiện')", more: 'Xem voucher', moreAction: "go('vouchers')"}
];
let adminBanners = [];
let bannerIndex = 0, bannerTimer = null, bannerHover = false, bannerFocus = false;
function activeBannerCount() {
    return adminBanners.length > 0 ? adminBanners.length : bannerSlides.length;
}
const reduceMotion = () => Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)').matches);
let bannerPaused = reduceMotion();
function bannerArt(id, position) {
    const p = products.find(x => String(x.id) === String(id)) || products[Math.abs(Number(id) || 0) % products.length];
    if (!p) return '';
    return '<div class="banner-product banner-product-' + position + '">' + visual(p).replace('class="product-image"', 'class="banner-image"').replace('class="accessory-photo"', 'class="accessory-photo banner-accessory"').replace('loading="lazy"', 'loading="eager"') + '<strong>' + esc(p.name) + '</strong></div>';
}
function bannerMarkup() {
    if (adminBanners.length > 0) {
        if (bannerIndex >= adminBanners.length) bannerIndex = 0;
        return '<section id="store-banner" class="store-banner" aria-label="Banner khuyến mãi" aria-roledescription="carousel"><div class="banner-viewport"><div id="banner-track" class="banner-track" style="transform:translateX(-' + (bannerIndex * 100) + '%)">' + adminBanners.map((b, i) => {
            const active = i === bannerIndex;
            return '<article class="banner-slide' + (active ? ' is-active' : '') + '" style="padding:0;min-height:320px;max-height:380px;overflow:hidden;background:#1971C2;" aria-roledescription="slide" aria-label="' + esc(b.label) + '" aria-hidden="' + (!active) + '" ' + (active ? '' : 'inert') + '><img src="' + esc(b.imageUrl) + '" alt="' + esc(b.label) + '" style="width:100%;height:360px;object-fit:cover;display:block;"></article>';
        }).join('') + '</div></div><div class="banner-controls"><div class="banner-dots" aria-label="Chọn banner">' + adminBanners.map((b, i) => '<button type="button" class="banner-dot' + (i === bannerIndex ? ' active' : '') + '" aria-label="' + esc(b.label) + '" aria-pressed="' + (i === bannerIndex) + '" onclick="setBanner(' + i + ')"></button>').join('') + '</div><div class="banner-arrows"><button type="button" class="btn ui-icon-button banner-glass small" aria-label="Banner trước" onclick="setBanner(bannerIndex-1)">' + uiIcon('left') + '</button><button type="button" class="btn ui-icon-button banner-glass small" id="banner-pause" aria-label="' + (bannerPaused ? 'Phát tự động' : 'Tạm dừng') + '" aria-pressed="' + bannerPaused + '" onclick="toggleBannerPause()">' + uiIcon(bannerPaused ? 'play' : 'pause') + '</button><button type="button" class="btn ui-icon-button banner-glass small" aria-label="Banner tiếp theo" onclick="setBanner(bannerIndex+1)">' + uiIcon('right') + '</button></div></div><span class="sr-only" id="banner-status" aria-live="polite"></span></section>';
    }
    return '<section id="store-banner" class="store-banner" aria-label="Sản phẩm nổi bật" aria-roledescription="carousel"><div class="banner-viewport"><div id="banner-track" class="banner-track" style="transform:translateX(-' + (bannerIndex * 100) + '%)">' + bannerSlides.map((s, i) => {
        const active = i === bannerIndex;
        return '<article class="banner-slide banner-' + s.theme + (active ? ' is-active' : '') + '" aria-roledescription="slide" aria-label="' + esc(s.title) + '" aria-hidden="' + (!active) + '" ' + (active ? '' : 'inert') + '><div class="banner-copy"><span class="banner-brand">' + esc(s.tag) + '</span><h1>' + esc(s.title) + '</h1><p>' + esc(s.description) + '</p>' + (s.product ? '<div class="banner-price">' + money(pBy(s.product).price) + '</div>' : '') + '<div class="banner-actions">' + btn(esc(s.cta) + ' ' + uiIcon('arrow'), s.action, 'banner-action banner-white') + btn(esc(s.more), s.moreAction, 'banner-action banner-glass') + '</div></div><div class="banner-art" aria-hidden="true"><div class="banner-orbit orbit-one"></div><div class="banner-orbit orbit-two"></div>' + bannerArt(s.art[0], 'back') + bannerArt(s.art[1], 'front') + '</div></article>';
    }).join('') + '</div></div><div class="banner-controls"><div class="banner-dots" aria-label="Chọn banner">' + bannerSlides.map((s, i) => '<button type="button" class="banner-dot' + (i === bannerIndex ? ' active' : '') + '" aria-label="' + esc('Xem banner ' + s.title) + '" aria-pressed="' + (i === bannerIndex) + '" onclick="setBanner(' + i + ')"></button>').join('') + '</div><div class="banner-arrows"><button type="button" class="btn ui-icon-button banner-glass small" aria-label="Banner trước" onclick="setBanner(bannerIndex-1)">' + uiIcon('left') + '</button><button type="button" class="btn ui-icon-button banner-glass small" id="banner-pause" aria-label="' + (bannerPaused ? 'Phát tự động' : 'Tạm dừng') + '" aria-pressed="' + bannerPaused + '" onclick="toggleBannerPause()">' + uiIcon(bannerPaused ? 'play' : 'pause') + '</button><button type="button" class="btn ui-icon-button banner-glass small" aria-label="Banner tiếp theo" onclick="setBanner(bannerIndex+1)">' + uiIcon('right') + '</button></div></div><span class="sr-only" id="banner-status" aria-live="polite"></span></section>';
}
function stopBanner() {
    if (bannerTimer !== null) {
        clearTimeout(bannerTimer);
        bannerTimer = null
    }
}
function scheduleBanner() {
    stopBanner();
    if (!app.querySelector?.('#store-banner') || bannerPaused || bannerHover || bannerFocus || document.hidden || dialog.open)
        return;
    bannerTimer = setTimeout(() => {
        bannerTimer = null;
        setBanner(bannerIndex + 1, false)
    }, 5500);
}
function setBanner(index, manual = true) {
    const totalSlides = activeBannerCount();
    if (!totalSlides) return;
    bannerIndex = ((index % totalSlides) + totalSlides) % totalSlides;
    const root = app.querySelector?.('#store-banner');
    if (!root)
        return;
    root.querySelector('#banner-track').style.transform = 'translateX(-' + bannerIndex * 100 + '%)';
    root.querySelectorAll('.banner-slide').forEach((el, i) => {
        const active = i === bannerIndex;
        el.classList.toggle('is-active', active);
        el.setAttribute('aria-hidden', String(!active));
        el.toggleAttribute('inert', !active);
    });
    root.querySelectorAll('.banner-dot').forEach((el, i) => {
        const active = i === bannerIndex;
        el.classList.toggle('active', active);
        el.setAttribute('aria-pressed', String(active));
    });
    if (manual) {
        const curLabel = adminBanners.length > 0 ? adminBanners[bannerIndex].label : bannerSlides[bannerIndex].title;
        root.querySelector('#banner-status').textContent = curLabel;
        if (document.activeElement?.closest('.banner-slide[aria-hidden="true"]'))
            root.querySelector('.banner-dot.active').focus({preventScroll: true});
    }
    scheduleBanner();
}
function toggleBannerPause() {
    bannerPaused = !bannerPaused;
    const button = app.querySelector?.('#banner-pause');
    if (button) {
        const label = bannerPaused ? 'Phát tự động' : 'Tạm dừng';
        button.setAttribute('aria-label', label);
        button.setAttribute('aria-pressed', String(bannerPaused));
        (button.querySelector('.mantine-Button-label') || button).innerHTML = uiIcon(bannerPaused ? 'play' : 'pause');
    }
    // Explicit play resumes even when the pointer/button is still on the controls.
    if (!bannerPaused) {
        bannerHover = false;
        bannerFocus = false
    }
    scheduleBanner();
}
function wireBanner() {
    stopBanner();
    bannerHover = false;
    bannerFocus = false;
    const root = app.querySelector?.('#store-banner');
    if (!root)
        return;
    root.addEventListener('pointerenter', e => {
        if (e.pointerType === 'mouse') {
            bannerHover = true;
            stopBanner()
        }
    });
    root.addEventListener('pointerleave', () => {
        bannerHover = false;
        scheduleBanner()
    });
    root.addEventListener('focusin', e => {
        if (e.target.matches(':focus-visible')) {
            bannerFocus = true;
            stopBanner()
        }
    });
    root.addEventListener('focusout', e => {
        if (!root.contains(e.relatedTarget)) {
            bannerFocus = false;
            scheduleBanner()
        }
    });
    root.addEventListener('keydown', e => {
        if (e.key === 'ArrowLeft' || e.key === 'ArrowRight') {
            e.preventDefault();
            setBanner(bannerIndex + (e.key === 'ArrowRight' ? 1 : -1))
        }
    });
    let start = null;
    root.addEventListener('touchstart', e => {
        if (!e.target.closest('button,a'))
            start = {x: e.touches[0].clientX, y: e.touches[0].clientY}
    }, {passive: true});
    root.addEventListener('touchend', e => {
        if (!start)
            return;
        const x = e.changedTouches[0].clientX - start.x, y = e.changedTouches[0].clientY - start.y;
        start = null;
        if (Math.abs(x) > 45 && Math.abs(x) > Math.abs(y) * 1.25)
            setBanner(bannerIndex + (x < 0 ? 1 : -1))
    }, {passive: true});
    root.addEventListener('touchcancel', () => start = null, {passive: true});
    scheduleBanner();
}
function browseBanner(brand, cat) {
    filter = {q: '', brand, cat, price: '', sort: 'default'};
    render();
    document.getElementById('catalog-list')?.scrollIntoView?.({behavior: reduceMotion() ? 'auto' : 'smooth', block: 'start'});
}
function navMarkup(nav) {
    return '<div class="nav-shell"><button type="button" id="nav-prev" class="btn ui-icon-button small outline nav-arrow" aria-label="Cuộn tab sang trái" onclick="scrollNav(-1)" hidden>' + uiIcon('left') + '</button><nav class="nav" id="nav-scroll" aria-label="Điều hướng chính">' + nav.map(([id, label]) => '<button type="button" class="nav-tab ' + (page === id ? 'active' : '') + '" ' + (page === id ? 'aria-current="page"' : '') + ' data-page="' + id + '" onclick="go(\'' + id + '\')">' + uiIcon(id) + '<span>' + esc(label) + '</span></button>').join('') + '</nav><button type="button" id="nav-next" class="btn ui-icon-button small outline nav-arrow" aria-label="Cuộn tab sang phải" onclick="scrollNav(1)" hidden>' + uiIcon('right') + '</button></div>';
}
function scrollNav(direction) {
    const nav = app.querySelector?.('#nav-scroll');
    if (nav)
        nav.scrollBy({left: direction * Math.max(150, nav.clientWidth * .65), behavior: reduceMotion() ? 'auto' : 'smooth'});
}
function refreshNav() {
    const nav = app.querySelector?.('#nav-scroll'), prev = app.querySelector?.('#nav-prev'), next = app.querySelector?.('#nav-next');
    if (!nav || !prev || !next)
        return;
    const overflow = nav.scrollWidth - nav.clientWidth > 2;
    prev.hidden = !overflow;
    next.hidden = !overflow;
    prev.disabled = nav.scrollLeft <= 2;
    next.disabled = nav.scrollLeft + nav.clientWidth >= nav.scrollWidth - 2;
}
function wireNav(oldScroll = 0, restoreFocus = false) {
    const nav = app.querySelector?.('#nav-scroll');
    if (!nav)
        return;
    nav.scrollLeft = oldScroll;
    refreshNav();
    const current = nav.querySelector('[aria-current="page"]');
    if (current) {
        const n = nav.getBoundingClientRect(), t = current.getBoundingClientRect();
        if (t.left < n.left || t.right > n.right)
            nav.scrollLeft += t.left < n.left ? t.left - n.left - 6 : t.right - n.right + 6;
        if (restoreFocus)
            current.focus({preventScroll: true});
    }
    nav.addEventListener('scroll', refreshNav, {passive: true});
    refreshNav();
}
const mapPlace = 'Trung tâm Công nghệ Phần mềm - Đại học Cần Thơ, 01 Lý Tự Trọng, Cần Thơ, Việt Nam';
const mapQuery = encodeURIComponent(mapPlace);
const mapPlaceId = 'ChIJdSBzmh-IoDERc8oAK-v7Q_o';
function footerMarkup() {
    const mapSrc = 'https://maps.google.com/maps?q=' + mapQuery + '&amp;z=16&amp;output=embed';
    const mapLink = 'https://www.google.com/maps/search/?api=1&amp;query=' + mapQuery + '&amp;query_place_id=' + mapPlaceId;
    const directionLink = 'https://www.google.com/maps/dir/?api=1&amp;destination=' + mapQuery + '&amp;destination_place_id=' + mapPlaceId;
    return '<footer class="store-footer"><div class="footer-inner"><div class="footer-identity"><strong class="footer-brand"><span class="brand-mark">T</span> TechZone</strong><p>Điện thoại &amp; phụ kiện</p></div><div><strong>Mua sắm</strong><div class="footer-links"><button type="button" onclick="publicPage(\'catalog\')">Sản phẩm</button><button type="button" onclick="publicPage(\'vouchers\')">Ưu đãi</button></div></div><div><strong>Hỗ trợ khách hàng</strong><div class="footer-links"><button type="button" onclick="publicPage(\'feedback\')">Liên hệ</button><button type="button" onclick="publicPage(\'warranty\')">Bảo hành</button></div></div></div><section class="footer-location" aria-label="Vị trí Trung tâm Công nghệ Phần mềm"><div class="location-copy"><div class="location-icon">' + uiIcon('pin') + '</div><h3>Trung tâm Công nghệ Phần mềm</h3><p class="location-campus">Khu III – Trường Đại học Cần Thơ</p><p>01 Lý Tự Trọng, phường Ninh Kiều, TP. Cần Thơ, Việt Nam</p><div class="location-actions"><a class="btn primary" href="' + directionLink + '" target="_blank" rel="noopener noreferrer">' + uiIcon('map') + ' Chỉ đường</a><a class="btn outline" href="' + mapLink + '" target="_blank" rel="noopener noreferrer">Mở Google Maps ' + uiIcon('external') + '</a></div></div><div class="map-frame"><iframe title="Bản đồ Trung tâm Công nghệ Phần mềm – Đại học Cần Thơ" src="' + mapSrc + '" loading="lazy" referrerpolicy="no-referrer-when-downgrade" allowfullscreen></iframe></div></section><div class="copyright">© TechZone</div></footer><button type="button" id="back-to-top" class="btn primary ui-icon-button back-to-top" aria-label="Về đầu trang" onclick="scrollTopSmooth()" hidden>' + uiIcon('up') + '</button>';
}
function scrollTopSmooth() {
    window.scrollTo({top: 0, behavior: reduceMotion() ? 'auto' : 'smooth'})
}
function refreshBackTop() {
    const top = document.getElementById('back-to-top');
    if (top)
        top.hidden = (window.scrollY || 0) < 500
}
function mountFooter() {
    const target = document.getElementById('site-footer');
    if (target && !target.innerHTML) {
        target.innerHTML = footerMarkup();
        enhanceMantine(target)
    }
    refreshBackTop();
}
window.addEventListener?.('resize', refreshNav);
window.addEventListener?.('scroll', refreshBackTop, {passive: true});
document.addEventListener?.('visibilitychange', scheduleBanner);
