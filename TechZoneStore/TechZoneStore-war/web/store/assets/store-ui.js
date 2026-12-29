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
let bannerSlides = [];
// The fallback carousel uses the current catalog rather than fixed demo IDs.
function makeCatalogSlides() {
    const groups = [
        {theme:'apple', label:'Apple', items:products.filter(p=>p.brand==='Apple' && p.type==='phone')},
        {theme:'galaxy', label:'Samsung', items:products.filter(p=>p.brand==='Samsung' && p.type==='phone')},
        {theme:'xiaomi', label:'Xiaomi', items:products.filter(p=>p.brand==='Xiaomi' && p.type==='phone')},
        {theme:'accessories', label:'Phụ kiện', items:products.filter(p=>p.type==='accessory').sort((a,b)=>Number(b.cat==='Ốp lưng'||b.cat==='Kính cường lực')-Number(a.cat==='Ốp lưng'||a.cat==='Kính cường lực'))}
    ];
    const safeArg = v => "decodeURIComponent('" + encodeURIComponent(v).replace(/'/g,'%27') + "')";
    const slides = groups.filter(g=>g.items.length).map(g=>{
        const primary=g.items.find(p=>Number(p.stock)>0)||g.items[0];
        const second=g.items.find(p=>p.id!==primary.id)||primary;
        const accessory=g.theme==='accessories';
        return {theme:g.theme, tag:g.label.toUpperCase(), title:accessory?'Phụ kiện cho thiết bị':primary.name,
            description:accessory?'Tìm phụ kiện phù hợp cho điện thoại của bạn.':String(primary.spec||'Khám phá sản phẩm tại TechZone.'),
            product:accessory?null:primary.id, art:[second.id,primary.id],
            cta:accessory?'Xem phụ kiện':'Xem chi tiết', action:accessory?'chooseCatalog(\'\','+safeArg(primary.cat)+')':'detail('+Number(primary.id)+')',
            more:accessory?'Xem voucher':'Khám phá '+g.label,
            moreAction:accessory?"go('vouchers')":'chooseCatalog('+safeArg(primary.brand)+',\'\')'};
    });
    if (!slides.length && products.length) {
        const item=products[0];
        slides.push({theme:'apple',tag:'TECHZONE',title:item.name,description:item.spec||'Khám phá sản phẩm tại TechZone.',product:item.id,art:[item.id,item.id],cta:'Xem chi tiết',action:'detail('+Number(item.id)+')',more:'Xem sản phẩm',moreAction:'chooseCatalog()'});
    }
    return slides;
}
let adminBanners = [];
let bannerIndex=0, bannerTimer=null, bannerFocus=false;
const BANNER_INTERVAL=4000;
const reduceMotion=()=>Boolean(window.matchMedia?.("(prefers-reduced-motion: reduce)").matches);
function activeBannerCount(){return bannerSlides.length;}
function bannerArt(id, position) {
    const p=products.find(x=>String(x.id)===String(id));
    if(!p)return '';
    return '<div class="banner-product banner-product-'+position+'">'+visual(p).replace('class="product-image"','class="banner-image"').replace('class="accessory-photo"','class="accessory-photo banner-accessory"').replace('loading="lazy"','loading="eager"')+'<strong>'+esc(p.name)+'</strong></div>';
}
function catalogBannerContent(s) {
    return '<div class="banner-copy"><span class="banner-brand">'+esc(s.tag)+'</span><h1>'+esc(s.title)+'</h1><p>'+esc(s.description)+'</p>'+(s.product?'<div class="banner-price">'+money(pBy(s.product).price)+'</div>':'')+'<div class="banner-actions">'+btn(esc(s.cta)+' '+uiIcon('arrow'),s.action,'banner-action banner-white')+btn(esc(s.more),s.moreAction,'banner-action banner-glass')+'</div></div><div class="banner-art" aria-hidden="true"><div class="banner-orbit orbit-one"></div><div class="banner-orbit orbit-two"></div>'+bannerArt(s.art[0],'back')+bannerArt(s.art[1],'front')+'</div>';
}
function bannerImageFailed(img){
    const slide=img.closest('.banner-slide'); img.remove();
    slide.classList.remove('banner-custom');
    const fallback=slide.querySelector('.banner-image-fallback');
    if(fallback)fallback.hidden=false;
}
function bannerMarkup(){
    const catalogSlides=makeCatalogSlides();
    const custom=adminBanners.filter(b=>b.imageUrl && !/default-banner-\d+\.svg(?:$|\?)/i.test(b.imageUrl));
    bannerSlides=custom.map((b,i)=>({theme:'apple',title:b.label||'TechZone',imageUrl:b.imageUrl,fallback:catalogSlides[i%catalogSlides.length]})).concat(catalogSlides);
    if(!bannerSlides.length)return '<section class="store-banner banner-empty">TechZone · Điện thoại và phụ kiện</section>';
    bannerIndex=((bannerIndex%bannerSlides.length)+bannerSlides.length)%bannerSlides.length;
    const articles=bannerSlides.map((s,i)=>{
        const active=i===bannerIndex;
        const customImage=s.imageUrl;
        const content=customImage?'<img class="banner-admin-image" src="'+esc(s.imageUrl)+'" alt="'+esc(s.title)+'" onerror="bannerImageFailed(this)"><div class="banner-image-fallback" hidden>'+(s.fallback?catalogBannerContent(s.fallback):'<h1>TechZone</h1>')+'</div>':catalogBannerContent(s);
        return '<article class="banner-slide banner-'+s.theme+(active?' is-active':'')+(customImage?' banner-custom':'')+'" aria-roledescription="slide" aria-label="'+esc(s.title)+'" aria-hidden="'+(!active)+'" '+(active?'':'inert')+'>'+content+'</article>';
    }).join('');
    return '<section id="store-banner" class="store-banner" aria-label="Sản phẩm nổi bật" aria-roledescription="carousel"><div class="banner-viewport"><div id="banner-track" class="banner-track" style="transform:translateX(-'+bannerIndex*100+'%)">'+articles+'</div></div><div class="banner-controls auto-banner-controls"><div class="banner-dots" aria-hidden="true">'+bannerSlides.map((_,i)=>'<span class="banner-dot'+(i===bannerIndex?' active':'')+'"></span>').join('')+'</div></div></section>';
}
function stopBanner(){if(bannerTimer!==null){clearTimeout(bannerTimer);bannerTimer=null;}}
function scheduleBanner(){
    stopBanner();
    if(!app.querySelector?.('#store-banner')||activeBannerCount()<2||bannerFocus||document.hidden||dialog.open)return;
    bannerTimer=setTimeout(()=>{bannerTimer=null;setBanner(bannerIndex+1);},BANNER_INTERVAL);
}
function setBanner(index){
    if(!activeBannerCount())return;
    const root=app.querySelector?.('#store-banner');
    if(!root)return;
    const previous=bannerIndex;
    bannerIndex=((index%activeBannerCount())+activeBannerCount())%activeBannerCount();
    const track=root.querySelector('#banner-track');
    // Jump directly to the first slide at the end instead of sweeping backwards.
    if(previous===activeBannerCount()-1&&bannerIndex===0){
        track.style.transition='none';track.style.transform='translateX(0%)';void track.offsetWidth;track.style.transition='';
    }else{track.style.transform='translateX(-'+bannerIndex*100+'%)';}
    root.querySelectorAll('.banner-slide').forEach((el,i)=>{const active=i===bannerIndex;el.classList.toggle('is-active',active);el.setAttribute('aria-hidden',String(!active));el.toggleAttribute('inert',!active);});
    root.querySelectorAll('.banner-dot').forEach((el,i)=>el.classList.toggle('active',i===bannerIndex));
    scheduleBanner();
}
function wireBanner(){
    stopBanner();bannerFocus=false;
    const root=app.querySelector?.('#store-banner');if(!root)return;
    // A stationary mouse never stops autoplay; keyboard users can safely focus a CTA.
    root.addEventListener('focusin',e=>{if(e.target.matches(':focus-visible')){bannerFocus=true;stopBanner();}});
    root.addEventListener('focusout',e=>{if(!root.contains(e.relatedTarget)){bannerFocus=false;scheduleBanner();}});
    let start=null;
    root.addEventListener('touchstart',e=>{if(!e.target.closest('button,a'))start={x:e.touches[0].clientX,y:e.touches[0].clientY};},{passive:true});
    root.addEventListener('touchend',e=>{if(!start)return;const x=e.changedTouches[0].clientX-start.x,y=e.changedTouches[0].clientY-start.y;start=null;if(Math.abs(x)>45&&Math.abs(x)>Math.abs(y)*1.25)setBanner(bannerIndex+(x<0?1:-1));},{passive:true});
    root.addEventListener('touchcancel',()=>start=null,{passive:true});scheduleBanner();
}
function browseBanner(brand, cat) {
    chooseCatalog(brand, cat);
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
