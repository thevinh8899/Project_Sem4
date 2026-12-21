// Node.js smoke test of UI rendering and demo state transitions (no real browser).
const fs = require("node:fs"), vm = require("node:vm"), assert = require("node:assert/strict"), path = require("node:path");
const elements = new Map();
const doc = {getElementById(id){if(!elements.has(id))elements.set(id,{innerHTML:"",textContent:"",style:{},open:false,showModal(){this.open=true},close(){this.open=false},addEventListener(){}});return elements.get(id)}};
const stored=new Map(); const context=vm.createContext({document:doc,localStorage:{getItem:k=>stored.get(k),setItem:(k,v)=>stored.set(k,v)},window:{scrollTo(){}},structuredClone,setTimeout:fn=>{fn();return 1},clearTimeout(){},confirm:()=>true,console});
for(const script of ["vendor/mantine-templates.js","store-ui.js","app.js"])vm.runInContext(fs.readFileSync(path.join(__dirname,"../TechZone-user-war/web/assets",script),"utf8"),context);
const run=code=>vm.runInContext(code,context);
assert.equal(run("products.filter(p=>p.image).length"),12);
assert.equal(run("products.length"),28);
assert.equal(run("products.filter(p=>Number.isInteger(p.tile)).length"),16);
run("page='catalog';render()");
assert.equal((doc.getElementById("app").innerHTML.match(/class="product-image"/g)||[]).length,12);
assert.equal((doc.getElementById("app").innerHTML.match(/class="accessory-photo"/g)||[]).length,16);
run("setFilter('cat','Phụ kiện')");
assert.equal((doc.getElementById("app").innerHTML.match(/class="accessory-photo"/g)||[]).length,16);
assert.equal((doc.getElementById("app").innerHTML.match(/class="product-image"/g)||[]).length,0);
run("resetFilter()");
for (const img of run("products.filter(p=>p.image).map(p=>p.image)")) assert.ok(fs.existsSync(path.join(__dirname,"../TechZone-user-war/web",img)),img);


// Version changes update the actual modal photo and capacity; each variant is distinct.
const imageDir=path.join(__dirname,"../TechZone-user-war/web/assets/images");
for (const name of ["Phone_Variants.png","Phone_Accessory_Variants.png","Accessory_Variants.png"]) assert.ok(fs.existsSync(path.join(imageDir,name)),name);
let variantChecks=0;
for (const product of run("products.filter(p=>p.variants.length>1)")) {
  const images=product.variants.map(v=>run("variantVisual(pBy("+product.id+"),"+JSON.stringify(v)+")"));
  assert.equal(new Set(images).size,product.variants.length,product.name);
  const visualKeys=images.map(img=>img.match(/src="[^"]+"/)?.[0]||img.match(/class="[^"]+".*?style="[^"]+"/)?.[0].replace(/aria-label="[^"]*"|data-variant="[^"]*"/g,""));
  assert.equal(new Set(visualKeys).size,product.variants.length,product.name+" distinct visual assets");
  run("detail("+product.id+")");
  const modalMarkup=doc.getElementById("modal-content").innerHTML;
  assert.ok(modalMarkup.includes('onchange="changeVariant('+product.id+',this.value)"'));
  for(const [i,v] of product.variants.entries()){
    run("changeVariant("+product.id+","+JSON.stringify(v)+")");
    assert.equal(doc.getElementById("detail-product-image").innerHTML,images[i]);
    assert.equal(doc.getElementById("modal-content").innerHTML,modalMarkup,"The version selector and quantity field must not be recreated");
    const capacity=v.match(/^\d+\s*(GB|TB)\b/i);
    if(capacity)assert.ok(doc.getElementById("detail-product-spec").textContent.endsWith(capacity[0]),product.name+" capacity");
    assert.ok(run("cartProduct({id:"+product.id+",variant:"+JSON.stringify(v)+"})").includes(images[i]),product.name+" cart photo");
    variantChecks++;
  }
  run("closeModal()");
}
console.log("PASS: "+variantChecks+" version changes with distinct photos, selected capacity, preserved form, and matching cart photo.");
run("detail(1)");
assert.ok(doc.getElementById("modal-content").innerHTML.includes('onchange="changeVariant(1,this.value)"'));
run("changeVariant(1,'512 GB / Titan đen')");
assert.match(doc.getElementById("detail-product-image").innerHTML,/variant-atlas-phones/);
assert.match(doc.getElementById("detail-product-spec").textContent,/512 GB$/);
run("changeVariant(1,'256 GB / Titan sa mạc')");
assert.match(doc.getElementById("detail-product-image").innerHTML,/Apple_iPhone_16_Pro_Max.jpg/);
assert.match(doc.getElementById("detail-product-spec").textContent,/256 GB$/);
assert.match(run("cartProduct({id:1,variant:'512 GB / Titan đen',qty:1})"),/variant-atlas-phones/);
assert.match(run("cartProduct({id:6,variant:'Đen',qty:1})"),/variant-atlas-mixed/);
run("closeModal()");

for(const page of ["catalog","cart","orders","vouchers","warranty","statistics","feedback","account","notifications","approval","moderation","staffFeedback","kpi"]){run("page="+JSON.stringify(page)+";render()");assert.ok(doc.getElementById("app").innerHTML.includes("<h1>"),page)}
run("role='customer';page='catalog';addCart(1,'256 GB / Titan sa mạc',1);applyVoucher('TECHZONE500')");
assert.equal(run("state.cart.length"),1);
assert.equal(run("totals().discount"),500000);
run("placeOrder({method:{value:'Ví TechZone'},address:{value:'1'},card:{value:'1'}})");
assert.equal(run("state.orders[0].status"),"Pending");
assert.equal(run("state.cards[0].balance"),2510000);
assert.equal(run("state.orders[0].paid"),true);
run("changeRole('staff');approveOrder(state.orders[0].id,{contact:{value:'confirmed'},stock:{checked:true},note:{value:'OK'}})");
assert.equal(run("state.orders[0].status"),"Awaiting Dispatch");
run("changeRole('customer');completeOrder('TZ260008',true)");
assert.equal(run("findOrder('TZ260008').status"),"Completed");
run("submitReview('TZ260003',{product:{value:'5'},stars:{value:5},comment:{value:'Good'},photo:{files:[]}})");
assert.equal(run("state.reviews[0].order"),"TZ260003");
run("topup({card:{value:'1'},amount:{value:'5000000'}})");
assert.equal(run("state.cards[0].balance"),7510000);
run("submitWarranty('TZ260003',5,{type:{value:'Bảo hành'},issue:{value:'Test'},evidence:{files:[]}})");
assert.equal(run("state.warranty[0].status"),"Pending Reception");
run("submitFeedback({name:{value:'Demo'},email:{value:'demo@example.com'},phone:{value:'0123456789'},subject:{value:'Demo'},message:{value:'Demo request'}});changeRole('staff');replyFeedback(state.tickets[0].id,'Demo reply')");
assert.equal(run("state.tickets[0].status"),"Replied");
run("logout();registerMode=true;render()");
assert.ok(doc.getElementById("app").innerHTML.includes("Đăng ký tài khoản"));
console.log("PASS: 13 page renders; cart/voucher/payment/approval/receipt/review/top-up/warranty/feedback state transitions.");
