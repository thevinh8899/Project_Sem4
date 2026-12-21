/* Optional real browser test. Install playwright locally and its Chromium, or set
 * TECHZONE_CHROMIUM to an existing executable. The external map is stubbed only in
 * this test; the production iframe retains its real Google Maps URL. */
const {chromium}=require('playwright');
const assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path'),http=require('node:http');
const web=path.resolve(__dirname,'../TechZone-user-war/web');
const mime={'.html':'text/html; charset=utf-8','.js':'text/javascript; charset=utf-8','.css':'text/css; charset=utf-8','.jpg':'image/jpeg','.png':'image/png'};
const server=http.createServer((req,res)=>{
  const file=path.resolve(web,'.'+new URL(req.url,'http://localhost').pathname.replace(/\/$/,'/index.html'));
  if(!file.startsWith(web+path.sep)||!fs.existsSync(file)||!fs.statSync(file).isFile()){res.writeHead(404);return res.end()}
  res.writeHead(200,{'Content-Type':mime[path.extname(file)]||'application/octet-stream'});fs.createReadStream(file).pipe(res);
});
(async()=>{
  await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
  const url='http://127.0.0.1:'+server.address().port+'/index.html';
  const browser=await chromium.launch({headless:true,executablePath:process.env.TECHZONE_CHROMIUM||undefined,args:['--no-sandbox','--disable-dev-shm-usage','--disable-gpu','--no-zygote']});
  try{
    const errors=[];
    const desktop=await browser.newPage({viewport:{width:1440,height:1000}});
    desktop.on('pageerror',error=>errors.push(error.message));
    desktop.on('response',r=>{if(r.url().startsWith(url.split('/index.html')[0])&&r.status()>=400&&!r.url().endsWith('/favicon.ico'))errors.push(r.status()+' '+r.url())});
    await desktop.route('https://maps.google.com/**',route=>route.fulfill({contentType:'text/html',body:'<!doctype html><html><body style="font-family:Arial;background:#e6eef8;display:grid;place-items:center;height:95vh;color:#1746a5">Google Maps (network isolated in test)</body></html>'}));
    await desktop.goto(url);
    await desktop.locator('.mantine-Button-root').first().waitFor();
    assert.ok(await desktop.locator('button.btn.mantine-Button-root').count()>45);
    assert.ok(await desktop.locator('button.nav-tab.mantine-Button-root[aria-current=page]').count()===1);
    assert.equal(await desktop.locator('button.btn:not(.mantine-Button-root)').count(),0);
    assert.equal(await desktop.locator('.banner-slide[aria-hidden=false]').count(),1);
    assert.match(await desktop.locator('.banner-slide.is-active h1').innerText(),/iPhone 16 Pro Max/);
    await desktop.waitForTimeout(350);
    assert.ok(await desktop.locator('.banner-image').evaluateAll(imgs=>imgs.every(x=>x.complete&&x.naturalWidth>0)));
    if(process.env.TECHZONE_SCREENSHOTS)await desktop.screenshot({path:'/tmp/techzone-ui-desktop.png'});
    await desktop.waitForTimeout(6000);
    assert.match(await desktop.locator('.banner-slide.is-active h1').innerText(),/Galaxy/);
    await desktop.getByRole('button',{name:'Tạm dừng',exact:true}).click();
    assert.equal(await desktop.locator('#banner-pause').getAttribute('aria-pressed'),'true');
    await desktop.getByRole('button',{name:'Banner tiếp theo',exact:true}).click();
    assert.match(await desktop.locator('.banner-slide.is-active h1').innerText(),/Kết nối/);
    await desktop.waitForTimeout(700);
    if(process.env.TECHZONE_SCREENSHOTS)await desktop.screenshot({path:'/tmp/techzone-ui-banner3.png'});
    await desktop.getByRole('button',{name:'Mua sắm phụ kiện',exact:true}).click();
    assert.match(await desktop.locator('.results-info').innerText(),/16 sản phẩm/);
    await desktop.getByRole('button',{name:'Xóa bộ lọc',exact:true}).click();
    await desktop.locator('button[aria-label="Xem chi tiết iPhone 16 Pro Max"]').click();
    const qty=desktop.locator('input[name=qty]');
    await qty.fill('2');
    await desktop.locator('select[name=variant]').selectOption('512 GB / Titan đen');
    assert.equal(await qty.inputValue(),'2');
    assert.match(await desktop.locator('#detail-product-spec').innerText(),/512 GB/);
    assert.equal(await desktop.locator('#detail-product-image .variant-atlas-phones').count(),1);
    const submit=desktop.getByRole('button',{name:'Thêm vào giỏ hàng',exact:true});
    assert.equal(await submit.evaluate(el=>el.type),'submit');
    assert.ok(await submit.evaluate(el=>el.classList.contains('mantine-Button-root')));
    await submit.click();
    assert.equal(await desktop.locator('dialog[open]').count(),0);
    await desktop.getByRole('button',{name:/Giỏ hàng \(2\)/,exact:true}).click();
    assert.match(await desktop.locator('.cart-product').innerText(),/512 GB \/ Titan đen/);
    assert.equal(await desktop.locator('.cart-product .variant-atlas-phones').count(),1);
    await desktop.evaluate(()=>window.originalMap=document.querySelector('.map-frame iframe'));
    await desktop.getByRole('button',{name:'Đơn hàng',exact:true}).click();
    assert.equal(await desktop.locator('[data-page=orders]').getAttribute('aria-current'),'page');
    assert.ok(await desktop.evaluate(()=>window.originalMap===document.querySelector('.map-frame iframe')));
    const src=await desktop.locator('.map-frame iframe').getAttribute('src');
    assert.match(decodeURIComponent(src),/01 Lý Tự Trọng/);
    assert.match(await desktop.getByRole('link',{name:'Chỉ đường',exact:true}).getAttribute('href'),/destination_place_id=ChIJdSBzmh-IoDERc8oAK-v7Q_o/);
    await desktop.locator('.footer-location').scrollIntoViewIfNeeded();
    if(process.env.TECHZONE_SCREENSHOTS)await desktop.screenshot({path:'/tmp/techzone-ui-footer.png'});
    const mobile=await browser.newPage({viewport:{width:390,height:844},isMobile:true,hasTouch:true,reducedMotion:'reduce',deviceScaleFactor:1});
    mobile.on('pageerror',error=>errors.push(error.message));
    await mobile.route('https://maps.google.com/**',route=>route.fulfill({contentType:'text/html',body:'Map test'}));
    await mobile.goto(url);
    assert.equal(await mobile.locator('#banner-pause').getAttribute('aria-label'),'Phát tự động');
    assert.ok(await mobile.evaluate(()=>document.documentElement.scrollWidth<=window.innerWidth+1));
    assert.ok(await mobile.locator('#nav-next').isVisible());
    await mobile.locator('#nav-next').click();
    assert.ok(await mobile.locator('#nav-scroll').evaluate(el=>el.scrollLeft)>0);
    await mobile.getByRole('button',{name:'Banner tiếp theo',exact:true}).click();
    assert.match(await mobile.locator('.banner-slide.is-active h1').innerText(),/Galaxy/);
    await mobile.waitForTimeout(350);
    assert.ok(await mobile.locator('.banner-slide.is-active .banner-image').evaluateAll(imgs=>imgs.every(x=>x.complete&&x.naturalWidth>0)));
    if(process.env.TECHZONE_SCREENSHOTS)await mobile.screenshot({path:'/tmp/techzone-ui-mobile.png'});
    await mobile.evaluate(()=>{const active=document.querySelector('.banner-slide.is-active .banner-copy');const start=new Touch({identifier:1,target:active,clientX:250,clientY:300}),end=new Touch({identifier:1,target:active,clientX:120,clientY:305});active.dispatchEvent(new TouchEvent('touchstart',{bubbles:true,touches:[start]}));active.dispatchEvent(new TouchEvent('touchend',{bubbles:true,changedTouches:[end]}))});
    assert.match(await mobile.locator('.banner-slide.is-active h1').innerText(),/Kết nối/);
    assert.deepEqual(errors,[]);
    console.log('PASS: real Chromium; Mantine Button styling, submit behavior, automatic/manual carousel, pause, filter, variant/cart, navigation, persistent footer map URL, mobile scroll/tab and reduced motion.');
  }finally{await browser.close()}
})().catch(e=>{console.error(e);process.exitCode=1}).finally(()=>server.close());
