"use strict";
const $ = id => document.getElementById(id);
const money = n => Number(n || 0).toLocaleString("vi-VN") + " ₫";
const esc = v => String(v??"").replace(/[&<>"']/g, c => ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"}[c]));
const date = () => new Date().toISOString().slice(0, 10);
let products = [
    {
        "id": 1,
        "name": "iPhone 16 Pro Max",
        "brand": "Apple",
        "cat": "Điện thoại",
        "price": 27990000,
        "old": 32990000,
        "stock": 12,
        "type": "phone",
        "spec": "6.9 inch · A18 Pro · 256 GB",
        "variants": [
            "256 GB / Titan sa mạc",
            "512 GB / Titan đen"
        ],
        "image": "assets/images/Apple_iPhone_16_Pro_Max.jpg"
    },
    {
        "id": 9,
        "name": "iPhone 15 Pro",
        "brand": "Apple",
        "cat": "Điện thoại",
        "price": 21990000,
        "old": 25990000,
        "stock": 8,
        "type": "phone",
        "spec": "6.1 inch · A17 Pro · 128 GB",
        "variants": [
            "128 GB / Titan tự nhiên",
            "256 GB / Titan xanh"
        ],
        "image": "assets/images/Apple_iPhone_15_Pro.jpg"
    },
    {
        "id": 10,
        "name": "iPhone 14 Pro",
        "brand": "Apple",
        "cat": "Điện thoại",
        "price": 16990000,
        "old": 19990000,
        "stock": 6,
        "type": "phone",
        "spec": "6.1 inch · A16 Bionic · 128 GB",
        "variants": [
            "128 GB / Tím",
            "256 GB / Đen"
        ],
        "image": "assets/images/Apple_iPhone_14_Pro.jpg"
    },
    {
        "id": 8,
        "name": "iPhone 15",
        "brand": "Apple",
        "cat": "Điện thoại",
        "price": 15990000,
        "old": 18990000,
        "stock": 5,
        "type": "phone",
        "spec": "6.1 inch · Apple A16 · 128 GB",
        "variants": [
            "128 GB / Hồng",
            "128 GB / Đen"
        ],
        "image": "assets/images/Apple_iPhone_15.jpg"
    },
    {
        "id": 2,
        "name": "Galaxy S24 Ultra",
        "brand": "Samsung",
        "cat": "Điện thoại",
        "price": 23990000,
        "old": 29990000,
        "stock": 8,
        "type": "phone",
        "spec": "6.8 inch · Snapdragon 8 Gen 3 · 256 GB",
        "variants": [
            "256 GB / Titan xám",
            "512 GB / Titan đen"
        ],
        "image": "assets/images/Samsung_Galaxy_S24_Ultra.jpg"
    },
    {
        "id": 11,
        "name": "Galaxy Z Fold6",
        "brand": "Samsung",
        "cat": "Điện thoại",
        "price": 32990000,
        "old": 39990000,
        "stock": 4,
        "type": "phone",
        "spec": "Màn hình gập 7.6 inch · 256 GB",
        "variants": [
            "256 GB / Bạc",
            "512 GB / Xanh"
        ],
        "image": "assets/images/Samsung_Galaxy_Z_Fold6.jpg"
    },
    {
        "id": 12,
        "name": "Galaxy Z Flip6",
        "brand": "Samsung",
        "cat": "Điện thoại",
        "price": 19990000,
        "old": 25990000,
        "stock": 10,
        "type": "phone",
        "spec": "Màn hình gập 6.7 inch · 256 GB",
        "variants": [
            "256 GB / Bạc",
            "256 GB / Xanh"
        ],
        "image": "assets/images/Samsung_Galaxy_Z_Flip6.jpg"
    },
    {
        "id": 4,
        "name": "Galaxy S23 Ultra",
        "brand": "Samsung",
        "cat": "Điện thoại",
        "price": 14990000,
        "old": 18990000,
        "stock": 15,
        "type": "phone",
        "spec": "6.8 inch · Snapdragon 8 Gen 2 · 256 GB",
        "variants": [
            "256 GB / Đen",
            "256 GB / Xanh"
        ],
        "image": "assets/images/Samsung_Galaxy_S23_Ultra.jpg"
    },
    {
        "id": 13,
        "name": "Xiaomi 14 Ultra",
        "brand": "Xiaomi",
        "cat": "Điện thoại",
        "price": 21990000,
        "old": 26990000,
        "stock": 7,
        "type": "phone",
        "spec": "6.73 inch · Snapdragon 8 Gen 3 · 512 GB",
        "variants": [
            "512 GB / Đen",
            "512 GB / Trắng"
        ],
        "image": "assets/images/Xiaomi_14_Ultra.jpg"
    },
    {
        "id": 14,
        "name": "Xiaomi 13 Pro",
        "brand": "Xiaomi",
        "cat": "Điện thoại",
        "price": 13990000,
        "old": 16990000,
        "stock": 5,
        "type": "phone",
        "spec": "6.73 inch · Snapdragon 8 Gen 2 · 256 GB",
        "variants": [
            "256 GB / Trắng",
            "256 GB / Đen"
        ],
        "image": "assets/images/Xiaomi_13_Pro.jpg"
    },
    {
        "id": 3,
        "name": "Redmi Note 13 Pro",
        "brand": "Xiaomi",
        "cat": "Điện thoại",
        "price": 4990000,
        "old": 5990000,
        "stock": 24,
        "type": "phone",
        "spec": "6.67 inch · AMOLED · 128 GB",
        "variants": [
            "128 GB / Xanh",
            "256 GB / Đen"
        ],
        "image": "assets/images/Xiaomi_Redmi_Note_13_Pro.jpg"
    },
    {
        "id": 15,
        "name": "Xiaomi 14",
        "brand": "Xiaomi",
        "cat": "Điện thoại",
        "price": 15990000,
        "old": 19990000,
        "stock": 9,
        "type": "phone",
        "spec": "6.36 inch · Snapdragon 8 Gen 3 · 256 GB",
        "variants": [
            "256 GB / Xanh",
            "512 GB / Đen"
        ],
        "image": "assets/images/Xiaomi_14.jpg"
    },
    {
        "id": 5,
        "name": "AirPods 4",
        "brand": "Apple",
        "cat": "Tai nghe",
        "price": 3290000,
        "old": 3990000,
        "stock": 20,
        "type": "earbuds",
        "spec": "Bluetooth · USB-C · âm thanh không dây",
        "variants": [
            "Trắng"
        ],
        "tile": 0
    },
    {
        "id": 6,
        "name": "Củ sạc USB-C 25W",
        "brand": "Samsung",
        "cat": "Sạc & cáp",
        "price": 390000,
        "old": 490000,
        "stock": 40,
        "type": "charger",
        "spec": "25W · USB-C · sạc nhanh",
        "variants": [
            "Trắng",
            "Đen"
        ],
        "tile": 1
    },
    {
        "id": 7,
        "name": "Redmi Buds 6",
        "brand": "Xiaomi",
        "cat": "Tai nghe",
        "price": 990000,
        "old": 1190000,
        "stock": 11,
        "type": "earbuds",
        "spec": "Bluetooth · hộp sạc · micro",
        "variants": [
            "Trắng",
            "Đen"
        ],
        "tile": 2
    },
    {
        "id": 16,
        "name": "Cáp sạc USB-C to USB-C 60W",
        "brand": "TechZone",
        "cat": "Sạc & cáp",
        "price": 190000,
        "old": 250000,
        "stock": 54,
        "type": "accessory",
        "spec": "60W · Dài 1 m · USB-C 2 đầu",
        "variants": [
            "Trắng",
            "Đen"
        ],
        "tile": 3
    },
    {
        "id": 17,
        "name": "Pin dự phòng 10.000 mAh",
        "brand": "TechZone",
        "cat": "Pin dự phòng",
        "price": 490000,
        "old": 650000,
        "stock": 28,
        "type": "accessory",
        "spec": "10.000 mAh · USB-C · 20W",
        "variants": [
            "Đen",
            "Xám"
        ],
        "tile": 4
    },
    {
        "id": 18,
        "name": "Đế sạc không dây từ tính 15W",
        "brand": "TechZone",
        "cat": "Sạc & cáp",
        "price": 390000,
        "old": 490000,
        "stock": 35,
        "type": "accessory",
        "spec": "Sạc không dây · Nam châm · USB-C",
        "variants": [
            "Trắng"
        ],
        "tile": 5
    },
    {
        "id": 19,
        "name": "Ốp lưng trong suốt chống sốc",
        "brand": "TechZone",
        "cat": "Ốp lưng",
        "price": 149000,
        "old": 199000,
        "stock": 60,
        "type": "accessory",
        "spec": "TPU trong · Bảo vệ cạnh và camera",
        "variants": [
            "iPhone 16 Pro Max",
            "iPhone 15",
            "Galaxy S24 Ultra"
        ],
        "tile": 6
    },
    {
        "id": 20,
        "name": "Ốp lưng silicone cao cấp",
        "brand": "TechZone",
        "cat": "Ốp lưng",
        "price": 219000,
        "old": 290000,
        "stock": 47,
        "type": "accessory",
        "spec": "Silicone mềm · Cầm nắm chắc tay",
        "variants": [
            "iPhone 16 Pro Max / Xanh",
            "iPhone 15 / Đen"
        ],
        "tile": 7
    },
    {
        "id": 21,
        "name": "Kính cường lực bảo vệ màn hình",
        "brand": "TechZone",
        "cat": "Kính cường lực",
        "price": 129000,
        "old": 179000,
        "stock": 80,
        "type": "accessory",
        "spec": "Kính trong suốt · Chống trầy xước",
        "variants": [
            "iPhone 16 Pro Max",
            "iPhone 15",
            "Galaxy S24 Ultra"
        ],
        "tile": 8
    },
    {
        "id": 22,
        "name": "Giá đỡ điện thoại gập gọn",
        "brand": "TechZone",
        "cat": "Giá đỡ",
        "price": 169000,
        "old": 229000,
        "stock": 32,
        "type": "accessory",
        "spec": "Điều chỉnh góc · Gập gọn",
        "variants": [
            "Đen",
            "Bạc"
        ],
        "tile": 9
    },
    {
        "id": 23,
        "name": "Giá đỡ điện thoại trên ô tô",
        "brand": "TechZone",
        "cat": "Giá đỡ",
        "price": 249000,
        "old": 329000,
        "stock": 24,
        "type": "accessory",
        "spec": "Kẹp khe điều hòa · Xoay linh hoạt",
        "variants": [
            "Đen"
        ],
        "tile": 10
    },
    {
        "id": 24,
        "name": "Tai nghe chụp tai Bluetooth",
        "brand": "TechZone",
        "cat": "Tai nghe",
        "price": 890000,
        "old": 1190000,
        "stock": 18,
        "type": "accessory",
        "spec": "Bluetooth · Đệm tai mềm · Micro",
        "variants": [
            "Đen",
            "Bạc"
        ],
        "tile": 11
    },
    {
        "id": 25,
        "name": "Đồng hồ thông minh dây silicone",
        "brand": "TechZone",
        "cat": "Đồng hồ",
        "price": 1290000,
        "old": 1590000,
        "stock": 17,
        "type": "accessory",
        "spec": "Màn hình cảm ứng · Bluetooth",
        "variants": [
            "Đen",
            "Xanh"
        ],
        "tile": 12
    },
    {
        "id": 26,
        "name": "Hub USB-C đa cổng",
        "brand": "TechZone",
        "cat": "Hub USB",
        "price": 590000,
        "old": 790000,
        "stock": 19,
        "type": "accessory",
        "spec": "USB-C · USB-A · HDMI",
        "variants": [
            "Bạc",
            "Xám"
        ],
        "tile": 13
    },
    {
        "id": 27,
        "name": "Tai nghe có dây USB-C",
        "brand": "TechZone",
        "cat": "Tai nghe",
        "price": 249000,
        "old": 349000,
        "stock": 31,
        "type": "accessory",
        "spec": "USB-C · Micro · Điều khiển âm lượng",
        "variants": [
            "Trắng"
        ],
        "tile": 14
    },
    {
        "id": 28,
        "name": "Đế sạc không dây 3 trong 1",
        "brand": "TechZone",
        "cat": "Sạc & cáp",
        "price": 790000,
        "old": 990000,
        "stock": 13,
        "type": "accessory",
        "spec": "Sạc điện thoại · Đồng hồ · Tai nghe",
        "variants": [
            "Trắng"
        ],
        "tile": 15
    }
];
let vouchers = [{code: "TECHZONE500", amount: 500000, min: 5000000, text: "Giảm 500.000 ₫ cho đơn từ 5.000.000 ₫"}, {code: "WELCOME100", amount: 100000, min: 1000000, text: "Giảm 100.000 ₫ cho đơn từ 1.000.000 ₫"}];
const seed = {profile: {name: "Bùi Mỹ Nguyên", email: "nguyen@example.com", phone: "0901234567", birth: "", gender: ""}, addresses: [{id: 1, name: "Bùi Mỹ Nguyên", phone: "0901234567", city: "Cần Thơ", ward: "Ninh Kiều", street: "Đường 30/4", def: true}], cards: [], cart: [], orders: [
        {id: "TZ260012", items: [{id: 3, variant: "128 GB / Xanh", qty: 1, price: 4990000}], total: 4990000, discount: 0, status: "Pending", pay: "COD", paid: false, day: "2026-12-18", customer: "Bùi Mỹ Nguyên", address: "Đường 30/4, Cần Thơ"},
        {id: "TZ260008", items: [{id: 6, variant: "Trắng", qty: 1, price: 390000}], total: 390000, discount: 0, status: "Delivering", pay: "COD", paid: false, evidence: true, day: "2026-12-15", customer: "Bùi Mỹ Nguyên", address: "Đường 30/4, Cần Thơ"},
        {id: "TZ260003", items: [{id: 5, variant: "Trắng", qty: 1, price: 3290000}], total: 3190000, discount: 100000, status: "Completed", pay: "Ví TechZone", paid: true, day: "2026-11-24", customer: "Bùi Mỹ Nguyên", address: "Đường 30/4, Cần Thơ", transaction: "TX001", before: 33000000, after: 29810000}
    ], reviews: [{id: 1, product: 1, author: "Khách hàng TechZone", stars: 5, comment: "Máy đẹp, giao hàng nhanh.", visible: true, reply: "Cảm ơn bạn đã mua hàng tại TechZone!"}, {id: 2, product: 5, author: "Khách hàng TechZone", stars: 4, comment: "Âm thanh tốt, dễ sử dụng.", visible: true, reply: ""}], tickets: [{id: "FB001", name: "Bùi Mỹ Nguyên", email: "nguyen@example.com", phone: "0901234567", subject: "Hỏi về chính sách bảo hành", message: "Cửa hàng hỗ trợ bảo hành trong bao lâu?", status: "New", reply: "", day: "2026-12-18"}], warranty: [], notifications: [], savedVouchers: [], transactions: [], audit: [], actor: {"status": "customer"}, voucher: ""};
const USER_KEY = "techzone-customer-v3:";
let activeAccountKey = "";
let state = structuredClone(seed);
let mockPaymentReady = false;
let voucherReady = false, voucherBusy = false;
let checkoutRequestId = "";
function requestId() {
    return window.crypto?.randomUUID?.() || "REQ-" + Date.now() + "-" + Math.random().toString(36).slice(2) + Math.random().toString(36).slice(2);
}
function freshCustomerState() {
    return {...structuredClone(seed), profile:{name:"",email:"",phone:"",birth:"",gender:""},addresses:[],cards:[],cart:[],orders:[],tickets:[],warranty:[],notifications:[],savedVouchers:[],transactions:[],audit:[],voucher:""};
}
function loadAccountState(accountId) {
    const key=USER_KEY+String(accountId);
    if(activeAccountKey===key) return;
    let restored={};
    try { restored=JSON.parse(localStorage.getItem(key)||"{}"); } catch {}
    state={...freshCustomerState(),...restored,cards:[],transactions:[],orders:[],savedVouchers:[]};
    state.notifications=(state.notifications||[]).filter(n=>!n.serverLedger);
    activeAccountKey=key;
}
let serverUser = {loggedIn: false, role: "guest", isAdmin: false, isStaff: false, fullName: ""};
let liveCategories = [];
let liveBrands = [];
let role = "customer", page = "catalog", filter = {q: "", brand: "", cat: "", price: "", sort: "default"}, orderFilter = "", staffFilter = "Pending", period = "all", feedbackFilter = "", reviewFilter = "", auth = false, toastTimer, processing = false;
const app = $("app"), dialog = $("modal");
const pBy = id => products.find(p => String(p.id) === String(id)) || products[0];
const cardDefault = () => state.cards.find(c => c.def) || state.cards[0];
const addrDefault = () => state.addresses.find(a => a.def) || state.addresses[0];
const idGen = prefix => prefix + Date.now().toString().slice(-9) + Math.floor(Math.random() * 90 + 10);
function save() {
    if(!activeAccountKey) return;
    // Cards and balance are authoritative in SQL Server, never stored in the browser.
    const {cards,transactions,orders,savedVouchers,...personal}=state;
    personal.notifications=(personal.notifications||[]).filter(n=>!n.serverLedger);
    try { localStorage.setItem(activeAccountKey,JSON.stringify(personal)); } catch {}
}
function toast(message, error = false) {
    const el = $("toast");
    el.textContent = message;
    el.className = error ? "toast-error" : "";
    el.style.display = "block";
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.style.display = "none", 3200)
}
function audit(msg) {
    state.audit.unshift({at: new Date().toLocaleString("vi-VN"), msg});
    save()
}
function update(message) {
    save();
    render();
    if (message)
        toast(message)
}
function h(title, desc = "") {
    return '<div class="heading"><h1>' + title + '</h1>' + (desc ? '<p>' + desc + '</p>' : '') + '</div>'
}
function btn(label, action, style = "secondary", extra = "") {
    return '<button type="button" class="btn ' + style + '" onclick="' + action + '" ' + extra + '>' + label + '</button>'
}
function field(label, control) {
    return '<div class="field"><label>' + label + '</label>' + control + '</div>'
}
function input(name, value = "", type = "text", extra = "") {
    return '<input name="' + name + '" type="' + type + '" value="' + esc(value) + '" ' + extra + '>'
}
function select(name, options, value = "", extra = "") {
    return '<select name="' + name + '" ' + extra + '>' + options.map(x => {
        let [v, l] = Array.isArray(x) ? x : [x, x];
        return '<option value="' + esc(v) + '" ' + (String(v) === String(value) ? "selected" : "") + '>' + esc(l) + '</option>'
    }).join("") + '</select>'
}
function table(head, rows) {
    return '<div class="table-wrap"><table><thead><tr>' + head.map(x => '<th>' + x + '</th>').join("") + '</tr></thead><tbody>' + rows.map(r => '<tr>' + r.map(x => '<td>' + x + '</td>').join("") + '</tr>').join("") + '</tbody></table></div>'
}
function empty(msg) {
    return '<div class="empty">' + msg + '</div>'
}
const customerNav = [["catalog", "Sản phẩm"], ["orders", "Đơn hàng"], ["vouchers", "Voucher"], ["warranty", "Bảo hành"], ["statistics", "Thống kê"], ["feedback", "Liên hệ"], ["account", "Tài khoản"]];
const staffNav = [["approval", "Duyệt đơn hàng"], ["moderation", "Kiểm duyệt đánh giá"], ["staffFeedback", "Phản hồi khách hàng"], ["kpi", "Thống kê KPI"]];
function publicPage(dest) {
    if (processing)
        return;
    role = "customer";
    go(dest)
}
function go(dest) {
    if (processing)
        return;
    page = dest;
    render();
    scrollTopSmooth()
}
function changeRole(v) {
    if (processing)
        return;
    role = v;
    auth = true;
    go(v === "staff" ? "approval" : "catalog")
}
let lastRenderedView = "";
let catalogPage = 1;
const catalogPageSize = 20;
function render() {
    const nav = role === "staff" ? staffNav : customerNav, count = state.cart.reduce((a, b) => a + b.qty, 0);
    const oldScroll = app.querySelector?.('#nav-scroll')?.scrollLeft || 0;
    const restoreFocus = Boolean(document.activeElement?.classList?.contains('nav-tab'));
    const guestAllowed = page === "catalog" || page === "vouchers" || page === "feedback";
    let content;
    if (!auth && !guestAllowed)
        content = loginPage();
    else {
        const views = {catalog, cart, orders, vouchers: voucherPage, warranty, statistics, feedback, account, notifications, approval, moderation, staffFeedback, kpi};
        content = (views[page] || catalog)()
    }
    const viewKey = role + '|' + page + '|' + auth, enter = viewKey !== lastRenderedView;
    lastRenderedView = viewKey;
    const roleSwitcher = (serverUser.isAdmin || serverUser.isStaff)
        ? select("role", [["customer", "Khách hàng"], ["staff", "Nhân viên duyệt đơn"]], role, 'aria-label="Khu vực tài khoản" onchange="changeRole(this.value)"')
        : '';
    const adminBtn = serverUser.isAdmin ? btn('Trang Admin', "window.location.href='../faces/admin/index.xhtml'", "outline small") : '';
    const authButtons = auth
        ? (role === 'customer' ? '<button type="button" class="header-account" onclick="go(\'account\')">' + uiIcon('account') + '<span class="header-account-copy"><small>Tài khoản</small><strong>' + esc(serverUser.fullName || state.profile.name) + '</strong></span></button>' : '<span class="header-account">' + esc(serverUser.fullName || state.profile.name) + '</span>')
          + (role === "customer" ? btn(uiIcon('bell') + ' <span>Thông báo (' + state.notifications.length + ')</span>', "go('notifications')", "outline small") + btn(uiIcon('cart') + ' <span>Giỏ hàng (' + count + ')</span>', "go('cart')", "primary small") : "")
          + btn(uiIcon('logout') + ' Đăng xuất', "logout()", "outline small")
        : btn(uiIcon('cart') + ' Giỏ hàng', "go('cart')", "outline small")
          + btn(uiIcon('login') + ' Đăng nhập', "window.location.href='../faces/login.xhtml'", "outline small")
          + btn('Đăng ký', "window.location.href='../faces/register.xhtml'", "primary small");
    const shopSearch = role === 'customer' ? '<form class="header-search" role="search" onsubmit="event.preventDefault();searchCatalog(this.q.value)"><label class="sr-only" for="header-query">Tìm sản phẩm</label><input id="header-query" name="q" value="' + esc(filter.q) + '" placeholder="Bạn muốn tìm điện thoại hay phụ kiện?" autocomplete="off"><button type="submit" aria-label="Tìm kiếm">' + uiIcon('search') + '<span>Tìm kiếm</span></button></form>' : '';
    app.innerHTML = '<header class="store-header retail-header"><div class="top"><button type="button" class="brand" aria-label="TechZone – Trang chủ" onclick="goHome()"><img class="retail-logo" src="../resources/images/techzone-icon.png" alt=""><span>Tech<span class="brand-accent">Zone</span><small>Điện thoại &amp; phụ kiện</small></span></button>' + shopSearch + '<div class="top-actions">' + roleSwitcher + adminBtn + authButtons + '</div></div>' + navMarkup(nav) + '</header><main class="retail-main ' + (role === 'customer' ? 'customer-main ' : '') + (page === 'catalog' ? 'catalog-main ' : '') + (enter ? 'page-enter' : '') + '">' + content + '</main>';
    enhanceMantine(app);
    mountFooter();
    wireNav(oldScroll, restoreFocus);
    wireBanner();
}
function accessoryPhoto(p) {
    return '<span class="accessory-photo" role="img" aria-label="' + esc(p.name) + '" style="--tile-x:' + ((p.tile % 4) * 100 / 3) + '%;--tile-y:' + (Math.floor(p.tile / 4) * 100 / 3) + '%"></span>'
}
function visual(p) {
    if (Number.isInteger(p.tile) && p.tile >= 0 && p.tile <= 15)
        return accessoryPhoto(p);
    if (p.image)
        return '<img class="product-image" src="' + esc(p.image) + '" alt="' + esc(p.name) + '" loading="lazy" decoding="async" onerror="productImageFailed(this)">';
    return p.type === "phone" ? '<span class="phone-illustration" role="img" aria-label="Ảnh minh họa điện thoại"><span class="phone-illustration-body"><span></span></span><small>Ảnh minh họa</small></span>' : p.type === "earbuds" ? '<div class="earbuds"></div>' : '<div class="charger"></div>'
}
function productImageFailed(img){
    img.onerror=null;
    const wrap=img.parentElement;
    if(wrap){const replacement=document.createElement('span');replacement.className='product-image-unavailable';replacement.textContent='Chưa có ảnh';img.replaceWith(replacement);}
}
// SKU is persistent in SQL; the numeric UI index may change when the catalog changes.
function cartRowProduct(row){return row.code?products.find(p=>p.code===row.code):products.find(p=>p.id===row.id);}
function syncCartWithCatalog(){
    let discarded=0;
    state.cart=state.cart.flatMap(row=>{
        if(!row.code){discarded++;return [];}
        const p=products.find(x=>x.code===row.code);
        if(!p){discarded++;return [];}
        return [{...row,id:p.id,name:p.name,price:p.price,variant:p.variants.includes(row.variant)?row.variant:p.variants[0]}];
    });
    return discarded;
}
// Product version imagery. null = the original catalog photograph (or accessory tile).
// Arrays follow each product's variants order; files are bundled locally.
const variantPhotos = {
    1: [null, ["phones", 1]],
    9: [null, ["phones", 3]],
    10: [null, ["phones", 5]],
    8: [null, ["phones", 7]],
    2: [null, ["phones", 9]],
    11: [null, ["phones", 11]],
    12: [["phones", 12], null],
    4: [["phones", 14], null],
    13: [null, ["mixed", 1]],
    14: [["mixed", 2], null],
    3: [["mixed", 4], ["mixed", 5]],
    15: [["mixed", 6], ["mixed", 7]],
    6: [null, ["mixed", 9]],
    7: [["mixed", 10], null],
    16: [null, ["mixed", 13]],
    17: [null, ["mixed", 15]],
    19: [["accessories", 10], ["accessories", 11], ["accessories", 12]],
    20: [null, ["accessories", 1]],
    21: [["accessories", 13], ["accessories", 14], ["accessories", 15]],
    22: [null, ["accessories", 3]],
    24: [null, ["accessories", 5]],
    25: [null, ["accessories", 7]],
    26: [null, ["accessories", 9]]
};
function variantVisual(p, variant) {
    const photo = !p.code ? variantPhotos[p.id]?.[p.variants.indexOf(variant)] : null;
    if (!photo) {
        const label = esc(p.name + (variant ? " – " + variant : ""));
        return visual(p).replace('alt="' + esc(p.name) + '"', 'alt="' + label + '"').replace('aria-label="' + esc(p.name) + '"', 'aria-label="' + label + '"');
    }
    const [atlas, tile] = photo;
    return '<span class="variant-photo variant-atlas-' + atlas + '" role="img" aria-label="' + esc(p.name + ' – ' + variant) + '" data-variant="' + esc(variant) + '" style="--tile-x:' + ((tile % 4) * 100 / 3) + '%;--tile-y:' + (Math.floor(tile / 4) * 100 / 3) + '%"></span>';
}
function variantSpec(p, variant) {
    const capacity = variant.match(/^\d+\s*(?:GB|TB)\b/i);
    return capacity ? p.spec.replace(/\d+\s*(?:GB|TB)\s*$/i, capacity[0]) : p.spec;
}
function changeVariant(id, variant) {
    const p = pBy(id);
    if (!p || !p.variants.includes(variant))
        return;
    const photo = $("detail-product-image"), spec = $("detail-product-spec");
    // Update only the photo/spec, preserving the selected version, quantity and form focus.
    if (photo && spec) {
        photo.innerHTML = variantVisual(p, variant);
        spec.textContent = variantSpec(p, variant);
    }
}
function cartProduct(r, showVersion = true) {
    const p = cartRowProduct(r);
    if(!p) return '<div class="cart-product"><strong>'+esc(r.name||r.code||"Sản phẩm đã ngừng bán")+'</strong></div>';
    return '<div class="cart-product">' + variantVisual(p, r.variant) + '<div><strong>' + esc(p.name) + '</strong>' + (showVersion ? '<br><small>' + esc(r.variant) + '</small>' : '') + '</div></div>'
}
function rating(id) {
    let items = state.reviews.filter(x => x.product === id && x.visible && !x.deleted);
    return items.length ? (items.reduce((a, b) => a + b.stars, 0) / items.length).toFixed(1) + " (" + items.length + ")" : "Chưa có đánh giá"
}
function productCard(p) {
    const percent = p.old > p.price && p.old > 0 ? Math.round((p.old - p.price) / p.old * 100) : 0;
    const available = Number(p.stock) > 0;
    return '<article class="card retail-product"><button type="button" class="visual product-visual" aria-label="Xem chi tiết ' + esc(p.name) + '" onclick="detail(' + p.id + ')">' + (percent > 0 ? '<span class="discount">Giảm ' + percent + '%</span>' : '') + visual(p) + '</button><div class="card-body"><div class="product-meta"><span class="product-brand">' + esc(p.brand) + '</span><span class="product-stock ' + (available ? 'in-stock' : 'out-stock') + '">' + (available ? 'Còn hàng' : 'Hết hàng') + '</span></div><h3><button class="product-title" type="button" onclick="detail(' + p.id + ')">' + esc(p.name) + '</button></h3><small class="product-spec">' + esc(p.spec || '') + '</small><small class="stars">★ ' + esc(rating(p.id)) + '</small><div class="price">' + money(p.price) + (percent ? '<span class="old">' + money(p.old) + '</span>' : '') + '</div><div class="actions">' + btn("Chi tiết", "detail(" + p.id + ")", "secondary") + btn("Thêm vào giỏ", "requestAddCart(" + p.id + ")", "primary", available ? '' : 'disabled') + '</div></div></article>'
}
function requireLoginModal(reason = "thêm sản phẩm vào giỏ hàng và đặt mua") {
    openModal("Yêu cầu đăng nhập", '<div style="text-align:center;padding:8px 4px 12px;"><p style="font-size:15px;color:#343A40;margin:0 0 8px;">Vui lòng <strong>đăng nhập</strong> để ' + esc(reason) + '.</p><p class="muted" style="margin:0 0 20px;">Nếu bạn chưa có tài khoản TechZone Store, hãy đăng ký miễn phí ngay bên dưới.</p><div class="actions center" style="gap:10px;flex-wrap:wrap;">' + btn("Đăng nhập ngay", "window.location.href='../faces/login.xhtml'", "primary") + btn("Đăng ký tài khoản", "window.location.href='../faces/register.xhtml'", "secondary") + btn("Tiếp tục xem sản phẩm", "closeModal()", "outline") + '</div></div>');
}
function requestAddCart(id) {
    if (!auth) {
        requireLoginModal("thêm sản phẩm vào giỏ hàng và đặt mua");
        return;
    }
    detail(id, true);
}
function goHome() {
    if (processing) return;
    if (role === 'staff') return go('approval');
    filter = {q: "", brand: "", cat: "", price: "", sort: "default"};
    catalogPage = 1;
    go('catalog');
}
function searchCatalog(query) {
    if (processing) return;
    filter = {q: String(query || '').trim(), brand: "", cat: "", price: "", sort: "default"};
    catalogPage = 1;
    page = 'catalog';
    render();
    scrollCatalog();
}
function scrollCatalog() {
    document.getElementById('catalog-list')?.scrollIntoView({behavior: reduceMotion() ? 'auto' : 'smooth', block: 'start'});
}
function chooseCatalog(brand = '', cat = '') {
    filter = {q:'', brand, cat, price:'', sort:'default'};
    catalogPage = 1;
    page = 'catalog';
    render();
    scrollCatalog();
}
function catalogTiles(catNames, brands) {
    const options=catNames.filter(cat=>products.some(p=>p.cat===cat)).map(cat=>({cat,product:products.find(p=>p.cat===cat&&p.stock>0)||products.find(p=>p.cat===cat)}));
    const categories='<section class="retail-category-section" aria-label="Danh mục sản phẩm"><div class="section-title"><h2>Danh mục sản phẩm</h2><button type="button" class="retail-link" onclick="chooseCatalog()">Xem tất cả →</button></div><div class="retail-category-grid category-grid-expanded">'+options.map(o=>'<button type="button" class="retail-category" data-cat="'+esc(o.cat)+'" onclick="chooseCatalog(&quot;&quot;,this.dataset.cat)"><span class="category-photo">'+(o.product?visual(o.product):uiIcon("catalog"))+'</span><strong>'+esc(o.cat)+'</strong></button>').join("")+'</div></section>';
    const brandButtons=brands.filter(b=>products.some(p=>p.brand===b)).map(b=>'<button type="button" class="brand-filter-chip" data-brand="'+esc(b)+'" onclick="chooseCatalog(this.dataset.brand,&quot;&quot;)">'+esc(b)+'</button>').join("");
    return categories+'<section class="brand-showcase" aria-label="Thương hiệu"><div class="section-title"><h2>Thương hiệu</h2></div><div class="brand-filter-grid">'+brandButtons+'</div></section>';
}
function retailHero(catNames, brands) {
    const rail = catNames.slice(0, 5).map(c => '<button type="button" class="category-rail-link" data-cat="' + esc(c) + '" onclick="chooseCatalog(\'\',this.dataset.cat)"><span>' + esc(c) + '</span><span aria-hidden="true">›</span></button>').join('') +
        brands.slice(0, 4).map(b => '<button type="button" class="category-rail-link" data-brand="' + esc(b) + '" onclick="chooseCatalog(this.dataset.brand,\'\')"><span>' + esc(b) + '</span><span aria-hidden="true">›</span></button>').join('');
    const accessory = products.find(p => p.cat==='Ốp lưng')||products.find(p=>p.type==='accessory');
    const phone = products.find(p => p.type === 'phone');
    const feature = (p, label, theme) => p ? '<button type="button" class="retail-feature ' + theme + '" data-cat="' + esc(p.cat) + '" onclick="chooseCatalog(\'\',this.dataset.cat)"><div><small>' + label + '</small><strong>' + esc(p.cat) + '</strong><span>Khám phá →</span></div><span class="feature-photo">' + visual(p) + '</span></button>' : '';
    return '<div class="retail-hero"><aside class="category-rail"><div class="rail-title">' + uiIcon('catalog') + '<strong>Danh mục</strong></div>' + rail + '<button class="category-rail-link rail-all" type="button" onclick="chooseCatalog()">Tất cả sản phẩm <span>›</span></button></aside>' + bannerMarkup() + '<div class="retail-features">' + feature(phone, 'Mua sắm', 'feature-phone') + feature(accessory, 'Thiết bị đi kèm', 'feature-accessory') + '</div></div>' +
        catalogTiles(catNames, brands) + '<div class="retail-services"><button type="button" onclick="go(\'vouchers\')">' + uiIcon('vouchers') + '<span><strong>Voucher ưu đãi</strong><small>Xem mã giảm giá</small></span></button><button type="button" onclick="go(\'orders\')">' + uiIcon('orders') + '<span><strong>Đơn hàng của bạn</strong><small>Theo dõi trạng thái</small></span></button><button type="button" onclick="go(\'warranty\')">' + uiIcon('warranty') + '<span><strong>Bảo hành</strong><small>Tra cứu &amp; gửi yêu cầu</small></span></button><button type="button" onclick="go(\'feedback\')">' + uiIcon('feedback') + '<span><strong>Liên hệ</strong><small>Gửi phản hồi</small></span></button></div>';
}
function catalog() {
    const brandPriority=["Apple","Samsung","Xiaomi","OPPO","vivo","realme","HONOR","Anker","UGREEN","Baseus","JBL","Sony","Belkin","Spigen","ESR","TechZone"];
    const brands=(liveBrands.length?liveBrands:Array.from(new Set(products.map(p=>p.brand).filter(Boolean)))).map(b=>typeof b==="string"?b:b.name).filter(Boolean).sort((a,b)=>{const rank=x=>brandPriority.includes(x)?brandPriority.indexOf(x):100;return rank(a)-rank(b)||a.localeCompare(b,"vi");});
    const catPriority=['Điện thoại thông minh','Điện thoại','Ốp lưng','Kính cường lực','Sạc & cáp','Sạc không dây','Pin dự phòng','Tai nghe Bluetooth','Tai nghe có dây','Tai nghe','Giá đỡ','Phụ kiện ô tô','Đồng hồ','Hub USB','Cáp chuyển đổi'];
    const catNames=(liveCategories.length?liveCategories.map(c=>c.name).filter(Boolean):Array.from(new Set(products.map(p=>p.cat).filter(Boolean)))).sort((a,b)=>{const rank=x=>catPriority.includes(x)?catPriority.indexOf(x):99;return rank(a)-rank(b)||a.localeCompare(b,'vi');});
    const brandOpts = [["", "Tất cả thương hiệu"], ...brands], catOpts = [["", "Tất cả danh mục"], ...catNames];
    let list = products.filter(p => String(p.name || '').toLowerCase().includes(filter.q.toLowerCase()) && (!filter.brand || p.brand === filter.brand) && (!filter.cat || p.cat === filter.cat) && (!filter.price || (filter.price === "low" ? p.price < 5000000 : filter.price === "mid" ? p.price >= 5000000 && p.price <= 15000000 : p.price > 15000000)));
    if (filter.sort === "asc") list.sort((a,b)=>a.price-b.price);
    if (filter.sort === "desc") list.sort((a,b)=>b.price-a.price);
    if(filter.sort==="default"&&!filter.q&&!filter.brand&&!filter.cat&&!filter.price){
        const phones=list.filter(p=>p.type==="phone"), accessories=list.filter(p=>p.type!=="phone");
        const mixed=[];
        for(let i=0;i<Math.max(phones.length,accessories.length);i++){
            if(phones[i])mixed.push(phones[i]);if(accessories[i])mixed.push(accessories[i]);
        }
        list=mixed;
    }
    const filtered = Boolean(filter.q || filter.brand || filter.cat || filter.price);
    const pageCount = Math.max(1, Math.ceil(list.length / catalogPageSize));
    catalogPage = Math.max(1, Math.min(catalogPage, pageCount));
    const shown = list.slice((catalogPage - 1) * catalogPageSize, catalogPage * catalogPageSize);
    const title = filter.q ? 'Kết quả tìm kiếm: ' + esc(filter.q) : (filter.brand || filter.cat ? esc([filter.cat, filter.brand].filter(Boolean).join(' · ')) : 'Khám phá sản phẩm');
    const pagination = pageCount > 1 ? '<nav class="catalog-pagination" aria-label="Phân trang sản phẩm">' + btn('‹ Trước', 'setCatalogPage(' + (catalogPage - 1) + ')', 'outline small', catalogPage === 1 ? 'disabled' : '') + Array.from({length:pageCount}, (_, i) => btn(String(i+1), 'setCatalogPage(' + (i+1) + ')', catalogPage === i+1 ? 'primary small' : 'outline small', catalogPage === i+1 ? 'aria-current="page"' : '')).join('') + btn('Sau ›', 'setCatalogPage(' + (catalogPage+1) + ')', 'outline small', catalogPage === pageCount ? 'disabled' : '') + '</nav>' : '';
    return (!filtered ? retailHero(catNames, brands) : '<div class="retail-breadcrumb"><button type="button" onclick="goHome()">Trang chủ</button><span>›</span><span>Sản phẩm</span></div>') + '<section id="catalog-list" class="retail-catalog"><div class="section-title catalog-section-title"><h1>' + title + '</h1><span class="results-info" aria-live="polite">' + list.length + ' sản phẩm</span></div><div class="retail-filters">' +
        field("Danh mục", select("cat", catOpts, filter.cat, 'aria-label="Danh mục" onchange="setFilter(\'cat\',this.value)"')) +
        field("Thương hiệu", select("brand", brandOpts, filter.brand, 'aria-label="Thương hiệu" onchange="setFilter(\'brand\',this.value)"')) +
        field("Mức giá", select("price", [["", "Tất cả mức giá"], ["low", "Dưới 5 triệu"], ["mid", "5 – 15 triệu"], ["high", "Trên 15 triệu"]], filter.price, 'aria-label="Mức giá" onchange="setFilter(\'price\',this.value)"')) +
        field("Sắp xếp", select("sort", [["default", "Mặc định"], ["asc", "Giá tăng dần"], ["desc", "Giá giảm dần"]], filter.sort, 'aria-label="Sắp xếp" onchange="setFilter(\'sort\',this.value)"')) +
        btn("Xóa bộ lọc", "resetFilter()", "outline") + '</div><div class="cards retail-cards">' + shown.map(productCard).join('') + '</div>' + (!list.length ? '<div class="panel retail-empty">' + empty("Không tìm thấy sản phẩm phù hợp.") + btn("Xóa bộ lọc", "resetFilter()", "primary") + '</div>' : '') + pagination + '</section>';
}
function setFilter(k, v) {
    filter[k] = v;
    catalogPage = 1;
    render();
    scrollCatalog();
}
function resetFilter() {
    filter = {q: "", brand: "", cat: "", price: "", sort: "default"};
    catalogPage = 1;
    render();
    scrollCatalog();
}
function setCatalogPage(n) {
    catalogPage = n;
    render();
    scrollCatalog();
}
function openModal(title, body) {
    $("modal-content").innerHTML = '<div class="modal-head"><button type="button" class="btn ui-icon-button outline small" aria-label="Đóng" onclick="closeModal()">' + uiIcon("close") + '</button></div><h2>' + title + '</h2>' + body;
    enhanceMantine($("modal-content"));
    stopBanner();
    if (!dialog.open)
        dialog.showModal()
}
function closeModal() {
    if (processing)
        return;
    dialog.close();
    scheduleBanner()
}
function detail(id, toCart = false) {
    const p = pBy(id), reviews = state.reviews.filter(r => r.product === id && r.visible && !r.deleted);
    openModal(esc(p.name), '<div class="two"><div class="visual detail-visual" id="detail-product-image">' + variantVisual(p, p.variants[0]) + '</div><div><span class="tag">' + p.brand + '</span><p class="price section-gap">' + money(p.price) + '</p><p id="detail-product-spec" aria-live="polite">' + esc(variantSpec(p, p.variants[0])) + '</p><p class="muted">Còn ' + p.stock + ' sản phẩm</p><form class="section-gap" onsubmit="event.preventDefault();addCart(' + id + ',this.variant.value,Number(this.qty.value))">' + field("Phiên bản", select("variant", p.variants, p.variants[0], 'aria-label="Phiên bản" onchange="changeVariant(' + id + ',this.value)"')) + field("Số lượng", input("qty", 1, "number", 'required min="1" max="' + p.stock + '"')) + '<button class="btn full">Thêm vào giỏ hàng</button></form></div></div><div class="review-heading"><h3 class="subtitle">Đánh giá sản phẩm · ' + rating(id) + '</h3><select aria-label="Lọc số sao" onchange="filterDetailReviews(this.value)"><option value="">Tất cả số sao</option><option value="5">5 sao</option><option value="4">4 sao</option><option value="3">3 sao</option><option value="2">2 sao</option><option value="1">1 sao</option></select></div><div id="review-list">' + (reviews.length ? reviews.map(r => '<div class="list-row" data-review-stars="' + r.stars + '"><div><strong>' + esc(r.author) + '</strong><p class="stars">' + "★".repeat(r.stars) + '</p><p>' + esc(r.comment) + '</p>' + (r.reply ? '<p class="notice">TechZone: ' + esc(r.reply) + '</p>' : '') + '</div></div>').join("") : empty("Chưa có đánh giá.")) + '</div><p class="empty" id="review-empty" hidden>Không có đánh giá phù hợp.</p>')
}
function filterDetailReviews(stars) {
    const rows = Array.from(document.querySelectorAll("#review-list [data-review-stars]"));
    rows.forEach(row => row.hidden = Boolean(stars && row.dataset.reviewStars !== stars));
    document.getElementById("review-empty").hidden = !stars || !rows.length || rows.some(row => !row.hidden);
}
function addCart(id, variant, qty) {
    if (!auth) {
        requireLoginModal("thêm sản phẩm vào giỏ hàng và đặt mua");
        return;
    }
    if (!Number.isInteger(qty) || qty < 1)
        return toast("Số lượng không hợp lệ.", true);
    let p = products.find(x=>x.id===id);
    if (!p || !p.variants.includes(variant))
        return toast("Phiên bản không hợp lệ.", true);
    let total = state.cart.filter(x => p.code?x.code===p.code:x.id===id).reduce((a, b) => a + b.qty, 0);
    if (total + qty > p.stock)
        return toast("Số lượng vượt quá hàng còn trong kho.", true);
    let row = state.cart.find(x => (p.code?x.code===p.code:x.id===id) && x.variant === variant);
    if (row)
        row.qty += qty;
    else
        state.cart.push({id, code:p.code||null,name:p.name,variant,qty,price:p.price});
    closeModal();
    update("Đã thêm sản phẩm vào giỏ hàng.")
}
const voucherCodeKey=code=>String(code||"").trim().toUpperCase();
function findVoucher(code){const key=voucherCodeKey(code);return vouchers.find(v=>voucherCodeKey(v.code)===key);}
function totals() {
    const sub=state.cart.reduce((sum,row)=>sum+row.price*row.qty,0);
    const selected=findVoucher(state.voucher);
    const v=selected&&sub>=Number(selected.min||0)?selected:null;
    let disc=0;
    if(v){const type=String(v.type||"").trim().toUpperCase();
        if((type==="PERCENT"||type==="ACCESSORY_BUNDLE")&&Number(v.percent)>0){
            // Match Java BigDecimal HALF_UP for the two-decimal SQL percentages.
            const hundredths=Math.round(Number(v.percent)*100);
            disc=Math.floor((sub*hundredths+5000)/10000);
            if(Number(v.maxDiscount)>0)disc=Math.min(disc,Number(v.maxDiscount));
        }else disc=Number(v.amount)||0;
        disc=Math.max(0,Math.min(disc,sub));
    }
    return {sub,discount:disc,total:Math.max(0,sub-disc),voucher:v,selected,missing:selected?Math.max(0,Number(selected.min||0)-sub):0};
}
function changeQty(i, v) {
    const r = state.cart[i], n = Number(v);
    if (!Number.isInteger(n) || n < 1 || n + state.cart.filter((x, j) => j !== i && x.id === r.id).reduce((a, b) => a + b.qty, 0) > (cartRowProduct(r)?.stock||0)) {
        toast("Số lượng vượt kho hoặc không hợp lệ.", true);
        render();
        return
    }
    r.qty = n;
    update()
}
function removeCart(i) {
    state.cart.splice(i, 1);
    update("Đã xóa sản phẩm.")
}
function applyVoucher(rawCode){
    const entry=findVoucher(rawCode);
    if(!entry)return toast("Voucher không tồn tại, đã hết hạn hoặc hết lượt.",true);
    state.voucher=voucherCodeKey(entry.code);
    const missing=totals().missing;
    update(missing?"Đã chọn voucher. Mua thêm "+money(missing)+" để đủ điều kiện.":"Đã áp dụng voucher.");
}
function voucherCartControls(t){
    const saved=vouchers.filter(v=>state.savedVouchers.includes(voucherCodeKey(v.code)));
    const all=Array.from(new Set(saved.map(v=>voucherCodeKey(v.code))));
    const choices=all.map(code=>{const v=findVoucher(code);return [code,code+" · Đơn từ "+money(v.min)];});
    let html='<form onsubmit="event.preventDefault();applyVoucher(this.elements.code.value)">'+field("Mã voucher",input("code",state.voucher,"text",'placeholder="Nhập mã voucher" maxlength="30"'))+'<div class="actions">'+btn("Xóa mã","state.voucher=\'\';update()","outline small")+'<button type="submit" class="btn small">Áp dụng</button></div></form>';
    if(choices.length)html+=field("Voucher đã lưu",select("savedCode",[["","Chọn voucher đã lưu"],...choices],all.includes(state.voucher)?state.voucher:"",'onchange="if(this.value)applyVoucher(this.value)"'));
    html+=btn("Xem kho voucher","go(\'vouchers\')","outline small");
    if(t.selected)html+='<p class="voucher-cart-status '+(t.missing?'voucher-pending':'voucher-applied')+'">'+(t.missing?'Mua thêm '+money(t.missing)+' để dùng '+esc(t.selected.code):'Đã áp dụng '+esc(t.selected.code)+' · Giảm '+money(t.discount))+'</p>';
    return html;
}
function cart() {
    let t = totals();
    return h("Giỏ hàng & Thanh toán", "Kiểm tra sản phẩm, địa chỉ giao hàng và phương thức thanh toán.") + (state.cart.length ? '<div class="split"><div><div class="panel"><h3>Sản phẩm trong giỏ hàng</h3>' + table(["Sản phẩm", "Đơn giá", "Số lượng", "Thành tiền", ""], state.cart.map((r, i) => [cartProduct(r), money(r.price), '<input class="quantity" type="number" min="1" max="' + (cartRowProduct(r)?.stock||0) + '" value="' + r.qty + '" aria-label="Số lượng" onchange="changeQty(' + i + ',this.value)">', money(r.price * r.qty), btn("Xóa", "removeCart(" + i + ")", "danger small")])) + '</div><div class="panel"><h3>Địa chỉ giao hàng</h3>' + (addrDefault() ? '<p><strong>' + esc(addrDefault().name) + '</strong> · ' + esc(addrDefault().phone) + '</p><p>' + esc(addressText(addrDefault())) + '</p>' : empty("Chưa có địa chỉ.")) + btn("Quản lý địa chỉ", "go(\'account\')", "secondary") + '</div></div><div class="panel"><h3>Tóm tắt đơn hàng</h3>' + voucherCartControls(t) + '<div class="summary-row"><span>Tạm tính</span><strong>' + money(t.sub) + '</strong></div><div class="summary-row"><span>Giảm giá</span><strong>−' + money(t.discount) + '</strong></div><div class="summary-row total"><span>Tổng thanh toán</span><span>' + money(t.total) + '</span></div>' + btn("Tiến hành đặt hàng", "checkout()", "primary full") + '<p class="notice">Chọn COD hoặc thẻ ngân hàng giả lập khi đặt hàng.</p></div></div>' : '<div class="panel">' + empty("Giỏ hàng đang trống.") + (state.voucher?'<p class="voucher-cart-status voucher-pending">Đã chọn mã '+esc(state.voucher)+'. Hãy thêm sản phẩm vào giỏ để sử dụng.</p>':"") + '<div class="actions center">' + btn("Tiếp tục mua sắm", "go(\'catalog\')", "primary") + '</div></div>')
}
function addressText(a) {
    return [a.street, a.ward, a.city].filter(Boolean).join(", ")
}
const MOCK_BANKS = ["TechZone Bank","Vietcombank (giả lập)","BIDV (giả lập)","Techcombank (giả lập)","MB Bank (giả lập)", "ACB (giả lập)", "VPBank (giả lập)", "TPBank (giả lập)", "VietinBank (giả lập)", "Agribank (giả lập)"];
const MAX_TOPUP = 200000000;
function mockExpiry() {
    const d=new Date();return (d.getFullYear()+3)+"-"+String(d.getMonth()+1).padStart(2,"0");
}
function cardLabel(c){return c.name+" •••• "+c.last+(c.def?" · Mặc định":"")}
function mockCardFields() {
    return '<div class="mock-card-fields"><div class="field"><label for="mock-card-number">Số thẻ giả lập</label><div class="mock-number-row"><input id="mock-card-number" name="cardNumber" type="text" required inputmode="numeric" autocomplete="off" maxlength="19" placeholder="9900 0000 0000 1234"><button type="button" class="btn secondary small" onclick="fillMockNumber(this.form)">Tạo số thẻ</button></div><small>Chỉ dùng số có dạng 9900 0000 0000 XXXX. Không nhập thẻ thật, CVV hay OTP.</small></div><div class="two">' +
        field("Ngân hàng",select("bank",MOCK_BANKS,MOCK_BANKS[0],'required aria-label="Ngân hàng giả lập"'))+
        field("Tên chủ thẻ",input("holder",state.profile.name,"text",'required maxlength="100" autocomplete="off" aria-label="Tên chủ thẻ"'))+'</div>'+
        field("Ngày hết hạn",input("expiry",mockExpiry(),"month",'required aria-label="Ngày hết hạn"'))+'</div>';
}
function fillMockNumber(form) {
    const suffix=String(Math.floor(Math.random()*10000)).padStart(4,"0");
    form.elements.cardNumber.value="9900 0000 0000 "+suffix;
}
function validMockCard(form) {
    const n=String(form.elements.cardNumber.value||"").replace(/[ -]/g,"");
    return /^990000000000[0-9]{4}$/.test(n) && MOCK_BANKS.includes(form.elements.bank.value) &&
        form.elements.holder.value.trim().length>0 && /^\d{4}-\d{2}$/.test(form.elements.expiry.value) &&
        form.elements.expiry.value>=date().slice(0,7);
}
function amountControl(value, id, change) {
    return '<div class="field"><label for="'+id+'">Số tiền nạp (₫)</label><input id="'+id+'" name="topup" type="number" min="0" max="'+MAX_TOPUP+'" step="1" value="'+value+'" required inputmode="numeric" '+(change?'oninput="'+change+'"':'')+'><div class="amount-presets">'+[1000000,5000000,10000000,20000000].map(n=>'<button type="button" class="btn outline small" onclick="setTopupAmount(this.form,'+n+')">'+money(n)+'</button>').join("")+'</div></div>';
}
function setTopupAmount(form,n){form.elements.topup.value=n;if(form.id==="checkout-form")refreshPaymentPreview(form);else refreshProfileTopup(form);}
function refreshProfileTopup(form){
    const balance=state.cards.find(c=>c.id===form.elements.card?.value)?.balance||0;
    const amount=Number(form.elements.topup?.value||0);
    const before=form.querySelector("[data-profile-before]"), after=form.querySelector("[data-profile-after]");
    if(before)before.textContent=money(balance);
    if(after)after.textContent=money(balance+(Number.isFinite(amount)?Math.max(0,amount):0));
}
function profileTopupSummary(balance,amount){
    return '<div class="payment-summary"><div><span>Số dư hiện tại</span><strong data-profile-before>'+money(balance)+'</strong></div><div class="payment-remaining"><span>Số dư sau khi nạp</span><strong data-profile-after>'+money(balance+amount)+'</strong></div></div>';
}
function topUpExactly(form){
    const balance=state.cards.find(c=>c.id===form.elements.card.value)?.balance||0;
    const missing=Math.max(0,totals().total-balance);
    setTopupAmount(form,missing?Math.max(1000,missing):0);
}
function checkout() {
    if(!auth)return requireLoginModal("đặt hàng");
    if(!state.addresses.length){toast("Thêm địa chỉ giao hàng trước.",true);go("account");return;}
    if(!state.cart.length)return;
    if(state.voucher&&!totals().voucher)return toast("Đơn chưa đủ điều kiện voucher. Thêm sản phẩm hoặc xóa mã để tiếp tục.",true);
    checkoutRequestId=requestId();
    const t=totals(), defaultCardId=cardDefault()?.id||"new";
    const cardChoices=[...state.cards.map(c=>[c.id,cardLabel(c)+" · "+money(c.balance)]),["new","+ Thêm thẻ mới"]];
    const methods=[["COD","Thanh toán khi nhận hàng (COD)"],["MOCK_CARD","Thẻ ngân hàng giả lập"]];
    openModal("Xác nhận đặt hàng",'<form id="checkout-form" class="checkout-form" onsubmit="event.preventDefault();placeOrder(this)">'+
        field("Địa chỉ nhận hàng",select("address",state.addresses.map(a=>[a.id,a.name+" · "+addressText(a)]),addrDefault().id,'required'))+
        '<div class="payment-choice"><p class="payment-label">Phương thức thanh toán</p><label class="payment-option"><input type="radio" name="method" value="COD" checked onchange="updatePaymentFields(this.form,true)"><span><strong>Thanh toán khi nhận hàng</strong><small>COD · Trả tiền khi nhận sản phẩm</small></span></label><label class="payment-option"><input type="radio" name="method" value="MOCK_CARD" onchange="updatePaymentFields(this.form,true)"><span><strong>Thẻ ngân hàng giả lập</strong><small>'+ (mockPaymentReady?'Thanh toán bằng số dư đã nạp':'Cần chạy SQL 003 để lưu và thanh toán') +'</small></span></label></div>'+
        '<fieldset id="mock-payment-area" class="mock-payment-area" hidden disabled><legend>Thẻ thanh toán</legend>'+
        field("Chọn thẻ",select("card",cardChoices,defaultCardId,'onchange="updatePaymentFields(this.form,true)" aria-label="Chọn thẻ thanh toán"'))+
        '<fieldset id="new-card-fields" class="new-card-fields" hidden disabled><legend>Thông tin thẻ mới</legend>'+mockCardFields()+'</fieldset>'+
        '<div class="payment-balance"><span>Số dư thẻ hiện tại</span><strong id="payment-balance">'+money(0)+'</strong></div><div class="payment-balance needed-topup"><span>Số tiền cần nạp thêm để đủ thanh toán</span><strong id="payment-need">'+money(t.total)+'</strong></div><button type="button" class="btn outline small" onclick="topUpExactly(this.form)">Nạp đúng số tiền còn thiếu</button>'+
        amountControl(0,"checkout-topup","refreshPaymentPreview(this.form)")+
        '<div class="payment-summary"><div><span>Số dư sau khi nạp</span><strong id="payment-funded">'+money(0)+'</strong></div><div><span>Trừ tiền đơn hàng</span><strong>−'+money(t.total)+'</strong></div><div class="payment-remaining"><span>Còn lại sau thanh toán</span><strong id="payment-after">'+money(0)+'</strong></div></div><p class="payment-warning" id="payment-warning" role="status"></p><p class="notice">Không kết nối ngân hàng thật. Thẻ mới chỉ được lưu vào tài khoản khi đơn hàng thanh toán thành công.</p></fieldset>'+
        '<div class="summary-row total"><span>Tổng thanh toán</span><span>'+money(t.total)+'</span></div><div class="form-footer"><button class="btn full" id="pay-btn">Đặt hàng COD</button></div><p class="notice" id="pay-status" role="status" aria-live="polite">Không phát sinh giao dịch tiền thật.</p></form>');
    const form=$("checkout-form");if(form)updatePaymentFields(form,false);
}
function updatePaymentFields(form,resetAmount){
    const mode=form.elements.method.value;
    const area=$("mock-payment-area"), newFields=$("new-card-fields"), pay=$("pay-btn");
    const isCard=mode==="MOCK_CARD";
    area.hidden=!isCard;area.disabled=!isCard;
    const newCard=isCard && form.elements.card.value==="new";
    newFields.hidden=!newCard;newFields.disabled=!newCard;
    if(isCard && resetAmount){
        const c=state.cards.find(c=>c.id===form.elements.card.value);
        const need=Math.max(0,totals().total-(c?.balance||0));
        form.elements.topup.value=need>0?Math.max(1000,need):0;
    }
    if(pay)pay.textContent=isCard?"Xác nhận thanh toán":"Đặt hàng COD";
    if(isCard)refreshPaymentPreview(form);else if(pay)pay.disabled=false;
}
function refreshPaymentPreview(form) {
    const card=state.cards.find(c=>c.id===form.elements.card.value), balance=card?.balance||0;
    const topup=Number(form.elements.topup.value), due=totals().total;
    const funded=balance+(Number.isFinite(topup)?topup:0), remaining=funded-due;
    const valid=Number.isSafeInteger(topup)&&topup>=0&&topup<=MAX_TOPUP&&(topup===0||topup>=1000)&&funded<=1000000000;
    $("payment-balance").textContent=money(balance);if($("payment-need"))$("payment-need").textContent=money(Math.max(0,due-balance));$("payment-funded").textContent=money(funded);$("payment-after").textContent=money(remaining);
    $("payment-warning").textContent=!valid?"Số tiền nạp không hợp lệ.":remaining<0?"Cần nạp thêm "+money(-remaining)+" để thanh toán.":"";
    if($("pay-btn"))$("pay-btn").disabled=!valid||remaining<0;
}
async function placeOrder(form) {
    if(processing||!state.cart.length||!auth)return;
    const method=form.elements.method.value,t=totals(),address=state.addresses.find(a=>String(a.id)===form.elements.address.value);
    if(!address)return toast("Vui lòng chọn địa chỉ.",true);
    const isCard=method==="MOCK_CARD";
    if(state.voucher&&!t.voucher)return toast("Voucher không đủ điều kiện. Vui lòng kiểm tra lại giỏ hàng.",true);
    if(state.cart.some(r=>!cartRowProduct(r)))return toast("Sản phẩm đã thay đổi, vui lòng kiểm tra giỏ hàng.",true);
    const params=new URLSearchParams({address:addressText(address),method,expectedTotal:String(t.total),voucherCode:t.voucher?voucherCodeKey(t.voucher.code):"",items:state.cart.map(r=>(r.code||String(r.id))+":"+r.qty).join(",")});
    if(isCard){
        const cardId=form.elements.card.value,amount=Number(form.elements.topup.value),card=state.cards.find(c=>c.id===cardId);
        if(cardId==="new"&&!validMockCard(form))return toast("Nhập số thẻ giả lập, tên chủ thẻ và ngày hết hạn hợp lệ.",true);
        if(!Number.isSafeInteger(amount)||amount<0||amount>MAX_TOPUP||(amount>0&&amount<1000)||(!card&&cardId!=="new")||(card?.balance||0)+amount<t.total)return toast("Số dư hoặc số tiền nạp không đủ.",true);
        params.set("cardId",cardId);params.set("topup",String(amount));params.set("expectedTotal",String(t.total));params.set("requestId",checkoutRequestId);
        if(cardId==="new")for(const key of ["cardNumber","bank","holder","expiry"])params.set(key,form.elements[key].value);
    } else if(method!=="COD")return toast("Phương thức không hợp lệ.",true);
    processing=true;
    form.inert=true;
    const button=$("pay-btn"),status=$("pay-status");
    button.disabled=true;status.textContent=isCard?"Đang xử lý thanh toán giả lập…":"Đang tạo đơn hàng…";
    try{
        const [res]=await Promise.all([fetch("../api/store/orders",{method:"POST",credentials:"same-origin",headers:{"Content-Type":"application/x-www-form-urlencoded;charset=UTF-8"},body:params.toString()}),isCard?new Promise(resolve=>setTimeout(resolve,3000)):Promise.resolve()]);
        const data=await res.json();
        if(!res.ok||!data.ok)throw new Error(data.error||"Không thể đặt hàng.");
        state.cart=[];state.voucher="";
        if(!isCard)state.notifications.unshift({id:idGen("NT"),text:"Đặt hàng thành công: "+data.orderId,order:data.orderId,day:date()});
        save();processing=false;closeModal();
        await bootstrapFromServer();go("orders");
        openModal(isCard?"Thanh toán thành công":"Đặt hàng thành công",'<div class="payment-result"><div class="payment-success-mark" aria-hidden="true">✓</div><h3>'+ (isCard?"Đã thanh toán "+money(data.total):"Đơn hàng của bạn đã được ghi nhận")+'</h3><p>Mã đơn hàng: <strong>'+esc(data.orderId)+'</strong></p><p class="muted">'+(isCard?"Thẻ và số dư đã lưu trong tài khoản TechZone.":"Thanh toán khi nhận hàng.")+'</p><div class="actions center">'+btn("Xem chi tiết đơn","closeModal();orderDetail(\'"+esc(data.orderId)+"\')","primary")+btn("Tiếp tục mua sắm","closeModal();goHome()","secondary")+'</div></div>');
    }catch(err){
        processing=false;form.inert=false;button.disabled=false;status.textContent=err.message||"Không kết nối được máy chủ. Vui lòng thử lại.";
        toast(status.textContent,true);
    }
}
const statusNames = {"Pending": "Chờ duyệt", "Awaiting Dispatch": "Chờ xuất kho", "Ready to Ship":"Sẵn sàng giao", "Delivering": "Đang giao", "Completed": "Hoàn thành", "Cancelled": "Đã hủy", New: "Mới", "In Progress": "Đang xử lý", Replied: "Đã phản hồi", "Pending Reception": "Chờ tiếp nhận", "Accepted for Reception": "Đã tiếp nhận", Rejected: "Từ chối"};
function badge(s) {
    return '<span class="status ' + (["Completed", "Replied", "Accepted for Reception"].includes(s) ? "good" : ["Cancelled", "Rejected"].includes(s) ? "bad" : s === "Pending" || s === "New" ? "warn" : "") + '">' + esc(statusNames[s] || s) + '</span>'
}
function findOrder(id) {
    return state.orders.find(x => x.id === id)
}
function orders() {
    const rows = state.orders.filter(o => !orderFilter || o.status === orderFilter);
    return h("Đơn hàng của tôi", "Xem chi tiết, theo dõi giao hàng, hủy đơn hoặc xác nhận đã nhận hàng.") + '<div class="panel"><div class="filter-bar">' + select("status", [["", "Tất cả trạng thái"], ...["Pending", "Awaiting Dispatch", "Ready to Ship", "Delivering", "Completed", "Cancelled"].map(s => [s, statusNames[s]])], orderFilter, 'onchange="orderFilter=this.value;render()"') + '</div>' + (rows.length ? table(["Mã đơn", "Ngày đặt", "Tổng tiền", "Thanh toán", "Trạng thái", "Thao tác"], rows.map(o => ['<strong>' + o.id + '</strong>', o.day, money(o.total), o.paid ? '<span class="status good">Đã thanh toán</span>' : o.status === "Cancelled" && o.refund ? '<span class="status good">Đã hoàn tiền</span>' : 'Chưa thanh toán', badge(o.status), btn("Chi tiết", "orderDetail(\'" + o.id + "\')", "secondary small")])) : empty("Không có đơn hàng.")) + '</div>'
}
function orderDetail(id) {
    let o = findOrder(id);
    if (!o)
        return;
    const rows = o.items.map(r => [cartProduct(r, false), esc(r.variant), r.qty, money(r.qty * r.price)]);
    let actions = role === "staff" && o.status === "Pending" ? btn("Xác minh / duyệt", "verifyOrder('" + id + "')", "primary") + btn("Hủy đơn", "cancelPrompt('" + id + "')", "danger") : role === "customer" ? (o.status === "Pending" ? btn("Hủy đơn", "cancelPrompt('" + id + "')", "danger") : o.status === "Delivering" ? btn("Xác nhận đã nhận", "receiptPrompt('" + id + "')", "primary") : o.status === "Completed" ? btn("Viết đánh giá", "reviewPrompt('" + id + "')", "secondary") + btn("Phiếu bán hàng", "salesReceipt('" + id + "')", "primary") : "") : "";
    openModal("Chi tiết đơn " + id, '<div class="two"><div><p><strong>Khách hàng:</strong> ' + esc(o.customer) + '</p><p><strong>Địa chỉ:</strong> ' + esc(o.address) + '</p><p><strong>Ngày đặt:</strong> ' + o.day + '</p></div><div><p><strong>Trạng thái:</strong> ' + badge(o.status) + '</p><p><strong>Phương thức:</strong> ' + o.pay + '</p><p><strong>Thanh toán:</strong> ' + (o.paid ? "Đã thanh toán" : o.refund ? "Đã hoàn tiền" : "Chưa thanh toán") + '</p></div></div><h3 class="subtitle">Sản phẩm</h3>' + table(["Sản phẩm", "Phiên bản", "SL", "Thành tiền"], rows) + '<div class="summary-row"><span>Voucher</span><span>−' + money(o.discount) + '</span></div><div class="summary-row total"><span>Tổng thanh toán</span><span>' + money(o.total) + '</span></div>' + (o.transaction ? '<p class="notice">Mã giao dịch ' + esc(o.transaction) + (o.cardId ? ' · Số dư ' + money(o.before) + ' → ' + money(o.after) : '') + '</p>' : '') + '<h3 class="subtitle">Tiến trình</h3><div class="timeline"><p>✓ Đã đặt đơn – ' + o.day + '</p><p>' + (o.status === "Cancelled" ? "Đã hủy: " + esc(o.cancelReason || "") : "Hiện tại: " + statusNames[o.status]) + '</p>' + (o.note ? '<p>Ghi chú xác minh: ' + esc(o.note) + '</p>' : '') + '</div><div class="actions center">' + actions + '</div>')
}
function cancelPrompt(id) {
    openModal("Hủy đơn " + id, '<form onsubmit="event.preventDefault();cancelOrder(\'' + id + '\',this.reason.value)">' + field("Lý do hủy", '<textarea name="reason" required placeholder="Nhập lý do..."></textarea>') + '<div class="form-footer"><button class="btn danger">Xác nhận hủy</button></div></form>')
}
async function syncOrderStatusServer(orderId,status,note) {
    try{
        const params=new URLSearchParams({orderId,status,note:note||""});
        const res=await fetch("../api/store/orders/status",{method:"POST",credentials:"same-origin",headers:{"Content-Type":"application/x-www-form-urlencoded;charset=UTF-8"},body:params.toString()});
        const data=await res.json();
        if(!res.ok||!data.ok)throw new Error(data.error||"Không cập nhật được đơn.");
        return true;
    }catch(e){toast(e.message||"Không kết nối được máy chủ.",true);return false;}
}
async function cancelOrder(id,reason){
    const o=findOrder(id);
    if(!o||o.status!=="Pending"||!reason.trim())return toast("Chỉ được hủy đơn chờ duyệt và phải có lý do.",true);
    if(!await syncOrderStatusServer(id,"Cancelled",reason))return;
    state.notifications.unshift({id:idGen("NT"),text:"Đơn "+id+" đã hủy",order:id,day:date()});
    save();closeModal();await bootstrapFromServer();
    toast("Đã hủy đơn. Nếu đã thanh toán bằng thẻ, số dư giả lập được hoàn vào thẻ.");
}
function receiptPrompt(id) {
    openModal("Xác nhận nhận hàng", '<form onsubmit="event.preventDefault();completeOrder(\'' + id + '\',this.received.checked)"><p class="notice">Chỉ xác nhận khi đã thực sự nhận được hàng.</p><label><input type="checkbox" name="received" required> Tôi đã nhận đúng sản phẩm.</label><div class="form-footer"><button class="btn">Xác nhận</button></div></form>')
}
async function completeOrder(id, received) {
    let o = findOrder(id);
    if (!o || !received)
        return toast("Không đủ điều kiện xác nhận nhận hàng.", true);
    if(!await syncOrderStatusServer(id, "Completed", "Khách xác nhận đã nhận"))return;
    o.status = "Completed";
    o.paid = true;
    o.completedDay = date();
    audit("Khách hàng hoàn tất " + id);
    closeModal();
    await bootstrapFromServer();
    toast("Đơn hàng đã hoàn thành.");
}
function reviewPrompt(id) {
    let o = findOrder(id);
    let available = o.items.filter(r => !state.reviews.some(x => x.order === id && x.product === r.id));
    if (!available.length)
        return toast("Bạn đã đánh giá tất cả sản phẩm trong đơn.", true);
    openModal("Đánh giá sản phẩm", '<form onsubmit="event.preventDefault();submitReview(\'' + id + '\',this)">' + field("Sản phẩm", select("product", available.map(r => [r.id, pBy(r.id).name]))) + field("Số sao", select("stars", [[5, "5 sao – rất tốt"], [4, "4 sao"], [3, "3 sao"], [2, "2 sao"], [1, "1 sao"]], 5)) + field("Nội dung đánh giá", '<textarea name="comment" required></textarea>') + field("Ảnh sản phẩm (tùy chọn)", '<input type="file" name="photo" accept="image/*">') + '<div class="form-footer"><button class="btn">Gửi đánh giá</button></div></form>')
}
function submitReview(id, f) {
    let o = findOrder(id), pid = Number(f.product.value);
    if (o.status !== "Completed" || !o.items.some(x => x.id === pid) || state.reviews.some(x => x.order === id && x.product === pid) || !f.comment.value.trim())
        return toast("Đánh giá không hợp lệ.", true);
    state.reviews.unshift({id: Date.now(), order: id, product: pid, author: state.profile.name, stars: Number(f.stars.value), comment: f.comment.value, visible: true, reply: "", photo: f.photo.files[0]?.name || ""});
    closeModal();
    update("Đã gửi đánh giá.")
}
function salesReceipt(id) {
    const o = findOrder(id);
    if (o.status !== "Completed" || !o.paid)
        return toast("Đơn chưa đủ điều kiện.", true);
    if (!o.receipt) {
        o.receipt = "RC-" + id;
        save()
    }
    openModal("Phiếu bán hàng nội bộ", '<div class="receipt"><p><strong>TechZone</strong></p><p>Mã phiếu: ' + o.receipt + '</p><p>Đơn hàng: ' + id + '</p><p>Khách: ' + esc(o.customer) + '</p>' + table(["Sản phẩm", "SL", "Thành tiền"], o.items.map(r => [pBy(r.id).name, r.qty, money(r.price * r.qty)])) + '<div class="summary-row total"><span>Đã thanh toán</span><span>' + money(o.total) + '</span></div><small>Phiếu bán hàng nội bộ, không phải hóa đơn điện tử.</small></div><div class="actions center section-gap">' + btn("Tải phiếu TXT", "downloadReceipt(\''+id+'\')", "primary") + '</div>')
}
function downloadReceipt(id) {
    const o = findOrder(id);
    let content = "TECHZONE – PHIẾU BÁN HÀNG NỘI BỘ\n" + o.receipt + "\nĐơn: " + id + "\nKhách: " + o.customer + "\n" + o.items.map(r => pBy(r.id).name + " x" + r.qty + " " + money(r.qty * r.price)).join("\n") + "\nTổng: " + money(o.total) + "\nKhông phải hóa đơn điện tử.";
    const url = URL.createObjectURL(new Blob([content], {type: "text/plain;charset=utf-8"})), a = document.createElement("a");
    a.href = url;
    a.download = o.receipt + ".txt";
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000)
}
function voucherPage(){
    const available=vouchers.filter(v=>state.savedVouchers.includes(voucherCodeKey(v.code)));
    const rest=vouchers.filter(v=>!state.savedVouchers.includes(voucherCodeKey(v.code)));
    const card=v=>{
        const code=voucherCodeKey(v.code),saved=state.savedVouchers.includes(code),type=String(v.type||"").toUpperCase();
        const discount=(type==="PERCENT"||type==="ACCESSORY_BUNDLE")?("Giảm "+Number(v.percent||0)+"%"):("Giảm "+money(v.amount));
        return '<article class="voucher voucher-card"><div class="voucher-value">'+esc(discount)+'</div><strong>'+esc(code)+'</strong><p>'+esc(v.text||"Ưu đãi mua sắm TechZone")+'</p><small>Đơn tối thiểu '+money(v.min)+(Number(v.maxDiscount)>0?' · Tối đa '+money(v.maxDiscount):'')+'</small><div class="actions"><button class="btn '+(saved?'outline':'primary')+'" data-code="'+esc(code)+'" onclick="'+(saved?'removeVoucher':'saveVoucher')+'(this.dataset.code)" '+(auth&&(!voucherReady||voucherBusy)?'disabled':'')+'>'+(saved?'Bỏ lưu':'Lưu voucher')+'</button><button class="btn secondary" data-code="'+esc(code)+'" onclick="useVoucher(this.dataset.code)">Dùng voucher</button></div></article>';
    };
    return h("Kho voucher","Lưu mã vào tài khoản và chọn khi mua sắm.")+(auth&&!voucherReady?'<p class="notice">Chưa có bảng lưu voucher trên máy chủ. Hãy chạy script SQL 003_TechZoneStore_Upgrade.sql.</p>':'')+
       (auth?'<section class="panel voucher-section"><h3>Voucher đã lưu ('+available.length+')</h3>'+(available.length?'<div class="voucher-grid">'+available.map(card).join("")+'</div>':empty("Chưa lưu voucher còn hiệu lực."))+'</section>':'')+
       '<section class="panel voucher-section"><h3>Voucher đang có</h3>'+(rest.length?'<div class="voucher-grid">'+rest.map(card).join("")+'</div>':empty("Không có thêm voucher khả dụng."))+'</section>';
}
async function changeSavedVoucher(code,action){
    if(!auth){requireLoginModal("lưu voucher vào tài khoản");return false;}
    if(!voucherReady||voucherBusy){toast("Chức năng lưu voucher chưa sẵn sàng.",true);return false;}
    voucherBusy=true;render();
    try{
        const res=await fetch("../api/store/vouchers",{method:"POST",credentials:"same-origin",headers:{"Content-Type":"application/x-www-form-urlencoded;charset=UTF-8"},body:new URLSearchParams({action,code:voucherCodeKey(code)}).toString()});
        const data=await res.json();
        if(!res.ok||!data.ok||!Array.isArray(data.savedVouchers))throw new Error(data.error||"Không thể cập nhật voucher.");
        state.savedVouchers=data.savedVouchers.map(voucherCodeKey);
        voucherBusy=false;update(action==="save"?"Đã lưu voucher vào tài khoản.":"Đã bỏ lưu voucher.");return true;
    }catch(e){voucherBusy=false;render();toast(e.message||"Không kết nối được máy chủ.",true);return false;}
}
function saveVoucher(code){return changeSavedVoucher(code,"save");}
function removeVoucher(code){return changeSavedVoucher(code,"remove");}
function useVoucher(code){
    if(!auth){requireLoginModal("áp dụng voucher và mua hàng");return;}
    const v=findVoucher(code);
    if(!v)return toast("Voucher không còn khả dụng.",true);
    state.voucher=voucherCodeKey(v.code);
    const missing=totals().missing;
    save();
    if(!state.cart.length||missing>0){
        go("catalog");
        toast("Đã chọn "+state.voucher+(missing?" · Mua thêm "+money(missing)+" để dùng mã.":". Thêm sản phẩm vào giỏ hàng."));
    }else{go("cart");toast("Đã áp dụng "+state.voucher+".");}
}
function account() {
    let p = state.profile;
    return h("Tài khoản của tôi", "Quản lý hồ sơ, địa chỉ nhận hàng và thẻ thanh toán.") + '<div class="two"><section class="panel"><h3>Thông tin cá nhân</h3><form onsubmit="event.preventDefault();saveProfile(this)">' + field("Họ và tên", input("name", p.name, "text", "required")) + field("Email", input("email", p.email, "email", "required")) + field("Số điện thoại", input("phone", p.phone, "tel", 'required pattern="[0-9+ ]{8,15}"')) + field("Ngày sinh", input("birth", p.birth, "date")) + field("Giới tính", select("gender", [["", "Chọn"], "Nam", "Nữ", "Khác"], p.gender)) + '<div class="form-footer"><button class="btn">Lưu hồ sơ</button>' + btn("Đổi mật khẩu", "passwordPrompt()", "secondary") + '</div></form></section><section class="panel"><h3>Sổ địa chỉ</h3>' + state.addresses.map(a => '<div class="list-row"><div><strong>' + esc(a.name) + '</strong> ' + (a.def ? '<span class="tag">Mặc định</span>' : '') + '<p>' + esc(a.phone) + '</p><p>' + esc(addressText(a)) + '</p><div class="actions">' + btn("Sửa", "addressPrompt(" + a.id + ")", "secondary small") + btn("Đặt mặc định", "defaultAddress(" + a.id + ")", "outline small") + btn("Xóa", "deleteAddress(" + a.id + ")", "danger small") + '</div></div></div>').join("") + btn("+ Thêm địa chỉ", "addressPrompt()", "primary full") + '</section></div><div class="two">' + cardManagement() + transactionHistory() + '</div>'
}
async function saveProfile(f) {
    state.profile = {name: f.name.value.trim(), email: f.email.value, phone: f.phone.value, birth: f.birth.value, gender: f.gender.value};
    try {
        const params = new URLSearchParams();
        params.append("name", state.profile.name);
        params.append("email", state.profile.email);
        params.append("phone", state.profile.phone);
        if (addrDefault()) params.append("address", addressText(addrDefault()));
        await fetch("../api/store/profile", {
            method: "POST",
            credentials: "same-origin",
            headers: {"Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
            body: params.toString()
        });
        serverUser.fullName = state.profile.name;
    } catch (e) {
        console.warn("saveProfile sync error:", e);
    }
    update("Đã lưu hồ sơ vào CSDL.");
}
function passwordPrompt() {
    openModal("Đổi mật khẩu", '<form onsubmit="event.preventDefault();if(this.newPass.value!==this.confirmPass.value){toast(\'Mật khẩu xác nhận không khớp.\',true);return}closeModal();toast(\'Đã xác nhận thông tin. Chức năng đổi mật khẩu chưa kết nối máy chủ.\')">' + field("Mật khẩu hiện tại", input("current", "", "password", "required")) + field("Mật khẩu mới", input("newPass", "", "password", 'required minlength="8"')) + field("Xác nhận mật khẩu", input("confirmPass", "", "password", 'required minlength="8"')) + '<div class="form-footer"><button class="btn">Xác nhận</button></div></form>')
}
function addressPrompt(id) {
    let a = state.addresses.find(x => x.id === id) || {};
    openModal(id ? "Sửa địa chỉ" : "Thêm địa chỉ", '<form onsubmit="event.preventDefault();saveAddress(' + (id || 0) + ',this)">' + field("Người nhận", input("name", a.name || state.profile.name, "text", "required")) + field("Số điện thoại", input("phone", a.phone || state.profile.phone, "tel", "required")) + field("Tỉnh / thành phố", input("city", a.city, "text", "required")) + field("Phường / xã", input("ward", a.ward, "text", "required")) + field("Số nhà, đường", input("street", a.street, "text", "required")) + '<label><input name="def" type="checkbox" ' + (a.def ? "checked" : "") + '> Đặt mặc định</label><div class="form-footer"><button class="btn">Lưu địa chỉ</button></div></form>')
}
function saveAddress(id, f) {
    let a = {id: id || Date.now(), name: f.name.value, phone: f.phone.value, city: f.city.value, ward: f.ward.value, street: f.street.value, def: f.def.checked || state.addresses.length === 0};
    if (a.def)
        state.addresses.forEach(x => x.def = false);
    let idx = state.addresses.findIndex(x => x.id === id);
    if (idx < 0)
        state.addresses.push(a);
    else
        state.addresses[idx] = a;
    if (!state.addresses.some(x => x.def))
        state.addresses[0].def = true;
    closeModal();
    update("Đã lưu địa chỉ.")
}
function defaultAddress(id) {
    state.addresses.forEach(a => a.def = a.id === id);
    update("Đã đổi địa chỉ mặc định.")
}
function deleteAddress(id) {
    if (!confirm("Xóa địa chỉ này?"))
        return;
    state.addresses = state.addresses.filter(x => x.id !== id);
    if (state.addresses.length && !state.addresses.some(x => x.def))
        state.addresses[0].def = true;
    update("Đã xóa địa chỉ.")
}
function cardManagement(){
    const card=cardDefault();
    const list=state.cards.map(c=>'<article class="saved-payment-card"><div class="saved-card-art"><span>'+esc(c.name)+'</span><span class="card-chip" aria-hidden="true"></span><strong>•••• •••• •••• '+esc(c.last)+'</strong><small>'+esc(c.holder)+' · '+esc(c.expiry)+'</small></div><div class="saved-card-info"><div><span class="muted">Số dư giả lập</span><strong class="saved-card-balance">'+money(c.balance)+'</strong></div>'+ (c.def?'<span class="status good">Mặc định</span>':'')+'</div><div class="actions">'+btn("Nạp tiền","topupPrompt(\'"+esc(c.id)+"\')","primary small")+(!c.def?btn("Đặt mặc định","defaultCard(\'"+esc(c.id)+"\')","outline small"):"")+btn("Gỡ thẻ","removeCard(\'"+esc(c.id)+"\')","danger small")+'</div></article>').join("");
    return '<section class="panel payment-profile"><h3>Thẻ thanh toán của tôi</h3><p class="muted">Thẻ và số dư được lưu riêng theo tài khoản; chỉ dùng trong TechZone.</p>'+
        (!mockPaymentReady?'<p class="notice">Cơ sở dữ liệu thanh toán chưa sẵn sàng. Chạy SQL 003_TechZoneStore_Upgrade.sql rồi thử lại.</p>':list||empty("Bạn chưa liên kết thẻ giả lập."))+
        '<div class="actions section-gap">'+btn("+ Thêm thẻ","cardPrompt()","primary")+(!mockPaymentReady?btn("Kiểm tra lại","bootstrapFromServer()","outline small"):"")+'</div></section>';
}
function transactionHistory(){
    return '<section class="panel"><h3>Lịch sử giao dịch</h3><p class="muted">Nạp tiền, thanh toán và hoàn tiền giả lập.</p>'+(state.transactions.length?table(["Ngày","Loại","Số tiền","Số dư sau",""],state.transactions.map(t=>[esc(t.day),esc(t.type),'<strong>'+money(t.amount)+'</strong>',money(t.after),btn("Chi tiết","transactionDetail(\'"+esc(t.id)+"\')","outline small")])):empty("Chưa có giao dịch mới."))+'</section>';
}
function cardPrompt() {
    if(!auth)return requireLoginModal("thêm thẻ");
    openModal("Thêm thẻ ngân hàng",'<form class="mock-card-form" data-request="'+requestId()+'" onsubmit="event.preventDefault();addCard(this)"><p class="notice">Thẻ chỉ dùng nội bộ TechZone. Không nhập thông tin thẻ ngân hàng thật.</p>'+mockCardFields()+amountControl(0,"profile-initial-topup","refreshProfileTopup(this.form)")+profileTopupSummary(0,0)+(mockPaymentReady?"":'<p class="notice">Cần chạy SQL 003 để lưu thẻ và số dư trên máy chủ.</p>')+'<p class="muted">Có thể để 0 ₫ và nạp sau.</p><div class="form-footer"><button class="btn full">Liên kết thẻ</button></div><p class="payment-warning" data-card-message role="status"></p></form>');
}
async function cardAction(params,form,message) {
    if(processing||!auth)return;
    processing=true;
    if(form)form.inert=true;
    try{
        const res=await fetch("../api/store/cards",{method:"POST",credentials:"same-origin",headers:{"Content-Type":"application/x-www-form-urlencoded;charset=UTF-8"},body:params.toString()});
        const data=await res.json();
        if(!res.ok||!data.ok)throw new Error(data.error||"Không thể cập nhật thẻ.");
        processing=false;if(form)closeModal();
        await bootstrapFromServer();
        toast(message);
    }catch(e){
        processing=false;if(form){form.inert=false;const status=form.querySelector("[data-card-message]");if(status)status.textContent=e.message;}
        toast(e.message||"Không kết nối được máy chủ.",true);
    }
}
async function addCard(form) {
    if(!validMockCard(form))return toast("Chỉ nhập số thẻ giả lập hợp lệ.",true);
    const topup=Number(form.elements.topup.value);
    if(!Number.isSafeInteger(topup)||topup<0||topup>MAX_TOPUP||(topup>0&&topup<1000))return toast("Số tiền nạp không hợp lệ.",true);
    const params=new URLSearchParams({action:"add",requestId:form.dataset.request,topup:String(topup)});
    for(const key of ["cardNumber","bank","holder","expiry"])params.set(key,form.elements[key].value);
    await cardAction(params,form,"Đã liên kết thẻ vào tài khoản.");
}
function defaultCard(id){cardAction(new URLSearchParams({action:"default",cardId:id}),null,"Đã đặt thẻ mặc định.");}
function removeCard(id){if(confirm("Bạn muốn gỡ thẻ này?"))cardAction(new URLSearchParams({action:"remove",cardId:id}),null,"Đã gỡ thẻ.");}
function topupPrompt(id){
    if(!state.cards.length)return cardPrompt();
    openModal("Nạp tiền giả lập",'<form data-request="'+requestId()+'" onsubmit="event.preventDefault();topup(this)">'+field("Thẻ thanh toán",select("card",state.cards.map(c=>[c.id,cardLabel(c)+" · "+money(c.balance)]),id||cardDefault()?.id,'required onchange="refreshProfileTopup(this.form)"'))+amountControl(1000000,"profile-topup","refreshProfileTopup(this.form)")+profileTopupSummary(state.cards.find(c=>c.id===(id||cardDefault()?.id))?.balance||0,1000000)+'<p class="notice">Chỉ cộng số dư giả lập, không phát sinh giao dịch ngân hàng.</p><div class="form-footer"><button class="btn full">Xác nhận nạp tiền</button></div><p class="payment-warning" data-card-message role="status"></p></form>');
}
async function topup(form){
    const n=Number(form.elements.topup.value),id=form.elements.card.value;
    if(!Number.isSafeInteger(n)||n<1000||n>MAX_TOPUP||!state.cards.some(c=>c.id===id))return toast("Thông tin nạp tiền không hợp lệ.",true);
    await cardAction(new URLSearchParams({action:"topup",cardId:id,topup:String(n),requestId:form.dataset.request}),form,"Nạp tiền giả lập thành công: "+money(n));
}
function notifications() {
    return h("Thông báo", "Theo dõi các giao dịch và thông báo đơn hàng.") + '<div class="panel">' + (state.notifications.length ? state.notifications.map(n => '<div class="list-row"><div><strong>' + esc(n.text) + '</strong><p class="muted">' + n.day + '</p></div>' + btn("Chi tiết", n.order ? "orderDetail(\'" + n.order + "\')" : "transactionDetail(\'" + n.transaction + "\')", "secondary small") + '</div>').join("") : empty("Chưa có thông báo.")) + '</div>'
}
function transactionDetail(id) {
    const t = state.transactions.find(x => x.id === id);
    if (!t)
        return;
    openModal("Chi tiết giao dịch", '<p><strong>Mã giao dịch:</strong> ' + t.id + '</p><p><strong>Loại:</strong> ' + t.type + '</p><div class="summary-row"><span>Số tiền</span><strong>' + money(t.amount) + '</strong></div><div class="summary-row"><span>Số dư trước</span><span>' + money(t.before) + '</span></div><div class="summary-row"><span>Số dư sau</span><span>' + money(t.after) + '</span></div>')
}
function warranty() {
    const eligible = state.orders.filter(o => o.status === "Completed");
    return h("Bảo hành & Đổi trả", "Tra cứu sản phẩm đã mua, gửi yêu cầu và theo dõi tiến độ tiếp nhận.") + '<div class="panel"><h3>Sản phẩm có thể tra cứu</h3>' + (eligible.length ? table(["Mã đơn", "Sản phẩm", "Ngày mua", "Thao tác"], eligible.flatMap(o => o.items.map(r => [o.id, pBy(r.id).name, o.day, btn("Tra cứu / gửi yêu cầu", "warrantyPrompt(\'" + o.id + "\'," + r.id + ")", "secondary small")]))) : empty("Chưa có đơn hoàn thành.")) + '</div><div class="panel"><h3>Yêu cầu của tôi</h3>' + (state.warranty.length ? table(["Mã yêu cầu", "Sản phẩm", "Loại", "Ngày gửi", "Trạng thái", "Thao tác"], state.warranty.map(t => [t.id, pBy(t.product).name, esc(t.type), t.day, badge(t.status), btn("Chi tiết", "warrantyDetail(\'" + t.id + "\')", "secondary small")])) : empty("Bạn chưa gửi yêu cầu bảo hành hoặc đổi trả.")) + '</div>'
}
function warrantyPrompt(order, product) {
    const o = findOrder(order), p = pBy(product);
    if (state.warranty.some(t => t.order === order && t.product === product && t.status !== "Rejected"))
        return toast("Sản phẩm đã có yêu cầu đang hoạt động.", true);
    openModal("Tra cứu bảo hành – " + esc(p.name), '<p><strong>Mã đơn:</strong> ' + order + '</p><p><strong>Ngày mua:</strong> ' + o.day + '</p><p class="notice">Bạn có thể gửi yêu cầu cho sản phẩm đã mua. Thời hạn và kết quả bảo hành thực tế cần nhân viên phụ trách kiểm tra.</p><form onsubmit="event.preventDefault();submitWarranty(\'' + order + '\',' + product + ',this)">' + field("Loại yêu cầu", select("type", ["Bảo hành", "Đổi / trả sản phẩm"])) + (p.cat === "Điện thoại" ? field("IMEI / Serial", input("imei", "", "text", "required")) : '<p class="muted">Phụ kiện: đối chiếu theo mục đơn hàng.</p>') + field("Mô tả vấn đề", '<textarea name="issue" required></textarea>') + field("Ảnh / video sản phẩm", '<input name="evidence" type="file" accept="image/*,video/*">') + '<div class="form-footer"><button class="btn">Gửi yêu cầu</button></div></form>')
}
function submitWarranty(order, product, f) {
    const o = findOrder(order);
    if (o.status !== "Completed" || state.warranty.some(t => t.order === order && t.product === product && t.status !== "Rejected") || !f.issue.value.trim())
        return toast("Yêu cầu không hợp lệ.", true);
    state.warranty.unshift({id: idGen("WR"), order, product, type: f.type.value, imei: f.imei?.value || "", issue: f.issue.value, evidence: f.evidence.files[0]?.name || "", status: "Pending Reception", day: date()});
    closeModal();
    update("Đã gửi yêu cầu, chờ bộ phận bảo hành tiếp nhận.")
}
function warrantyDetail(id) {
    const t = state.warranty.find(x => x.id === id);
    openModal("Yêu cầu " + id, '<p><strong>Đơn hàng:</strong> ' + t.order + '</p><p><strong>Sản phẩm:</strong> ' + pBy(t.product).name + '</p><p><strong>Trạng thái:</strong> ' + badge(t.status) + '</p><p><strong>Vấn đề:</strong> ' + esc(t.issue) + '</p>' + (t.imei ? '<p>IMEI: ' + esc(t.imei) + '</p>' : '') + (t.evidence ? '<p>Tệp đính kèm: ' + esc(t.evidence) + '</p>' : '') + '<p class="notice">Bộ phận bảo hành sẽ kiểm tra yêu cầu.</p>')
}
function feedback() {
    return h("Liên hệ & Phản hồi", "Gửi yêu cầu hỗ trợ và theo dõi phản hồi của TechZone.") + '<div class="two"><section class="panel"><h3>Gửi phản hồi</h3><form onsubmit="event.preventDefault();submitFeedback(this)">' + field("Họ tên", input("name", state.profile.name, "text", "required")) + field("Email", input("email", state.profile.email, "email", "required")) + field("Điện thoại", input("phone", state.profile.phone, "tel", "required")) + field("Tiêu đề", input("subject", "", "text", "required")) + field("Nội dung", '<textarea name="message" required></textarea>') + '<div class="form-footer"><button class="btn">Gửi phản hồi</button></div></form></section><section class="panel"><h3>Thông tin cửa hàng</h3><p><strong>TechZone – Mobile Phone & Accessories</strong></p><p class="section-gap">Gửi yêu cầu hỗ trợ qua biểu mẫu liên hệ và theo dõi phản hồi trong tài khoản của bạn.</p><h3 class="subtitle">Câu hỏi thường gặp</h3><details><summary>Thanh toán như thế nào?</summary><p>Chọn COD hoặc thẻ ngân hàng giả lập khi đặt hàng.</p></details><details><summary>Hủy đơn hàng?</summary><p>Chỉ có thể hủy đơn ở trạng thái Chờ duyệt.</p></details><details><summary>Gửi yêu cầu bảo hành?</summary><p>Vào mục Bảo hành và chọn đơn đã hoàn thành.</p></details></section></div><section class="panel"><h3>Phản hồi của tôi</h3>' + state.tickets.map(t => '<div class="list-row"><div><strong>' + esc(t.subject) + '</strong> ' + badge(t.status) + '<p>' + esc(t.message) + '</p>' + (t.reply ? '<p class="notice">TechZone: ' + esc(t.reply) + '</p>' : '') + '</div><small>' + t.day + '</small></div>').join("") + '</section>'
}
function submitFeedback(f) {
    let t = {id: idGen("FB"), name: f.name.value, email: f.email.value, phone: f.phone.value, subject: f.subject.value, message: f.message.value, status: "New", reply: "", day: date()};
    state.tickets.unshift(t);
    update("Đã gửi phản hồi " + t.id)
}
function metrics(items) {
    return '<div class="four">' + items.map(([label, value, desc]) => '<div class="metric"><span>' + label + '</span><strong>' + value + '</strong><small>' + desc + '</small></div>').join("") + '</div>'
}
function barChart(items, format = String) {
    const max = Math.max(1, ...items.map(x => x[1]));
    return '<div class="chart" role="img" aria-label="Biểu đồ: ' + esc(items.map(x => x[0] + ": " + format(x[1])).join(", ")) + '">' + items.map(([l, n]) => '<div class="bar-group"><small>' + esc(format(n)) + '</small><div class="bar" style="height:' + Math.max(2, n / max * 75) + '%"></div><small>' + esc(l) + '</small></div>').join("") + '</div>'
}
function datePeriod(o) {
    return period === "all" || String(o.completedDay || o.day).startsWith(period)
}
function statistics() {
    let all = state.orders.filter(datePeriod), paid = all.filter(o => o.status === "Completed" && o.paid), spent = paid.reduce((a, b) => a + b.total, 0), saved = paid.reduce((a, b) => a + b.discount, 0);
    let months = {};
    paid.forEach(o => {
        let m = (o.completedDay || o.day).slice(0, 7);
        months[m] = (months[m] || 0) + o.total
    });
    let bars = Object.entries(months).sort();
    return h("Thống kê mua sắm cá nhân", "Chỉ tính chi tiêu từ đơn hoàn thành và đã thanh toán.") + '<div class="panel"><div class="filter-bar"><label>Kỳ thống kê</label>' + select("period", [["all", "Tất cả"], ...Array.from(new Set(state.orders.map(o => (o.completedDay || o.day).slice(0, 7)))).map(m => [m, m])], period, 'onchange="period=this.value;render()"') + '</div>' + metrics([["Tổng chi tiêu", money(spent), "Đơn hoàn thành"], ["Đơn mua hàng", all.length, "Trong kỳ"], ["Tiết kiệm voucher", money(saved), "Đơn hoàn thành"], ["Điểm tích lũy", Math.floor(spent / 10000), "10.000 ₫ = 1 điểm"]]) + '</div><div class="two"><section class="panel"><h3>Chi tiêu theo tháng</h3>' + barChart(bars.length ? bars : [["Không có dữ liệu", 0]], n => (n / 1000000).toFixed(1) + " tr") + '</section><section class="panel"><h3>Đơn hàng theo trạng thái</h3>' + barChart(["Pending", "Awaiting Dispatch", "Ready to Ship", "Delivering", "Completed", "Cancelled"].map(s => [statusNames[s], all.filter(o => o.status === s).length])) + '</section></div>'
}
function approval() {
    let list = state.orders.filter(o => !staffFilter || o.status === staffFilter);
    return h("Xác minh và duyệt đơn hàng", "Theo dõi và xử lý các đơn hàng đang chờ duyệt.") + metrics([["Chờ duyệt", state.orders.filter(o => o.status === "Pending").length, "Cần xử lý"], ["Chờ xuất kho", state.orders.filter(o => o.status === "Awaiting Dispatch").length, "Đã chuyển kho"], ["Hoàn thành", state.orders.filter(o => o.status === "Completed").length, "Đã xử lý xong"], ["Đã hủy", state.orders.filter(o => o.status === "Cancelled").length, "Tất cả đơn"]]) + '<section class="panel section-gap"><h3>Danh sách đơn hàng</h3><div class="filter-bar">' + select("status", [["", "Tất cả"], ...["Pending", "Awaiting Dispatch", "Ready to Ship", "Delivering", "Completed", "Cancelled"].map(s => [s, statusNames[s]])], staffFilter, 'onchange="staffFilter=this.value;render()"') + '</div>' + (list.length ? table(["Mã đơn", "Khách hàng", "Ngày", "Tổng tiền", "Thanh toán", "Trạng thái", "Thao tác"], list.map(o => ['<strong>' + o.id + '</strong>', esc(o.customer), o.day, money(o.total), o.pay + (o.paid ? " · Đã trả" : ""), badge(o.status), '<div class="actions">' + btn("Chi tiết", "orderDetail(\'" + o.id + "\')", "outline small") + (o.status === "Pending" ? btn("Duyệt", "verifyOrder(\'" + o.id + "\')", "primary small") : "") + '</div>'])) : empty("Không có đơn hàng trong trạng thái này.")) + '</section>'
}
function verifyOrder(id) {
    const o = findOrder(id);
    if (!o || o.status !== "Pending")
        return;
    openModal("Xác minh đơn " + id, '<p><strong>Khách hàng:</strong> ' + esc(o.customer) + '</p><p><strong>Địa chỉ:</strong> ' + esc(o.address) + '</p><p><strong>Thanh toán:</strong> ' + o.pay + (o.paid ? " – đã trả" : "") + '</p><form onsubmit="event.preventDefault();approveOrder(\'' + id + '\',this)">' + field("Kết quả liên hệ", select("contact", [["confirmed", "Khách hàng đã xác nhận"], ["failed", "Không liên hệ được"]])) + field("Ghi chú xác minh", '<textarea name="note" required placeholder="Ghi nhận kết quả kiểm tra đơn..."></textarea>') + '<label><input type="checkbox" name="stock" required> Đã kiểm tra thông tin và tồn kho</label><div class="form-footer"><button class="btn">Duyệt và chuyển kho</button></div></form>')
}
async function approveOrder(id, f) {
    let o = findOrder(id);
    if (role !== "staff" || o.status !== "Pending" || f.contact.value !== "confirmed" || !f.stock.checked || !f.note.value.trim() || !o.address || o.pay !== "COD" && !o.paid)
        return toast("Đơn chưa đủ điều kiện duyệt.", true);
    if(!await syncOrderStatusServer(id, "Awaiting Dispatch", f.note.value))return;
    o.status = "Awaiting Dispatch";
    o.note = f.note.value;
    o.approvedBy = serverUser.fullName || state.profile.name;
    o.approvedDay = date();
    state.notifications.unshift({id: idGen("NT"), text: "Đơn " + id + " đã được duyệt", order: id, day: date()});
    audit("Duyệt đơn " + id);
    closeModal();
    await bootstrapFromServer();
    toast("Duyệt đơn thành công (đã lưu SQL Server).");
}
function moderation() {
    let list = state.reviews.filter(r => !r.deleted && (!reviewFilter || (reviewFilter === "visible" ? r.visible : !r.visible)));
    return h("Kiểm duyệt đánh giá", "Xem đánh giá, ẩn/hiện nội dung vi phạm và phản hồi thay mặt cửa hàng.") + '<section class="panel"><div class="filter-bar">' + select("filter", [["", "Tất cả"], ["visible", "Đang hiển thị"], ["hidden", "Đã ẩn"]], reviewFilter, 'onchange="reviewFilter=this.value;render()"') + '</div>' + (list.length ? list.map(r => '<div class="list-row"><div><strong>' + pBy(r.product).name + ' · ' + esc(r.author) + '</strong> <span class="stars">' + "★".repeat(r.stars) + '</span> <span class="status ' + (r.visible ? "good" : "warn") + '">' + (r.visible ? "Hiển thị" : "Đã ẩn") + '</span><p>' + esc(r.comment) + '</p>' + (r.reply ? '<p class="notice">TechZone: ' + esc(r.reply) + '</p>' : '') + '</div><div class="actions">' + btn(r.visible ? "Ẩn" : "Hiện", "reviewAction(" + r.id + ",\'toggle\')", "secondary small") + btn("Trả lời", "reviewAction(" + r.id + ",\'reply\')", "primary small") + btn("Xóa", "reviewAction(" + r.id + ",\'delete\')", "danger small") + '</div></div>').join("") : empty("Không có đánh giá.")) + '</section>'
}
function reviewAction(id, action) {
    let r = state.reviews.find(x => x.id === id);
    openModal(action === "reply" ? "Trả lời đánh giá" : action === "delete" ? "Xóa đánh giá" : r.visible ? "Ẩn đánh giá" : "Hiện đánh giá", '<p>' + esc(r.comment) + '</p><form class="section-gap" onsubmit="event.preventDefault();applyReviewAction(' + id + ',\'' + action + '\',this.content.value)">' + field(action === "reply" ? "Nội dung phản hồi" : "Lý do xử lý", '<textarea name="content" required>' + esc(action === "reply" ? r.reply : "") + '</textarea>') + '<div class="form-footer"><button class="btn ' + (action === "delete" ? "danger" : "") + '">Xác nhận</button></div></form>')
}
function applyReviewAction(id, action, content) {
    let r = state.reviews.find(x => x.id === id);
    if (role !== "staff" || !content.trim())
        return toast("Vui lòng nhập nội dung.", true);
    if (action === "reply")
        r.reply = content;
    else if (action === "delete") {
        r.deleted = true;
        r.visible = false
    } else
        r.visible = !r.visible;
    audit("Kiểm duyệt đánh giá " + id + " – " + action + ": " + content);
    closeModal();
    update("Đã cập nhật đánh giá.")
}
function staffFeedback() {
    let list = state.tickets.filter(t => !feedbackFilter || t.status === feedbackFilter);
    return h("Quản lý phản hồi khách hàng", "Xử lý yêu cầu hỗ trợ và gửi phản hồi để khách theo dõi.") + '<section class="panel"><div class="filter-bar">' + select("status", [["", "Tất cả"], ...["New", "In Progress", "Replied"].map(s => [s, statusNames[s]])], feedbackFilter, 'onchange="feedbackFilter=this.value;render()"') + '</div>' + (list.length ? table(["Mã yêu cầu", "Khách hàng", "Tiêu đề", "Ngày gửi", "Trạng thái", "Thao tác"], list.map(t => [t.id, esc(t.name), esc(t.subject), t.day, badge(t.status), btn("Xử lý", "feedbackPrompt(\'" + t.id + "\')", "primary small")])) : empty("Không có yêu cầu.")) + '</section>'
}
function feedbackPrompt(id) {
    let t = state.tickets.find(x => x.id === id);
    openModal("Xử lý phản hồi " + id, '<p><strong>' + esc(t.subject) + '</strong></p><p>' + esc(t.name) + ' · ' + esc(t.email) + '</p><p class="notice">' + esc(t.message) + '</p><form onsubmit="event.preventDefault();replyFeedback(\'' + id + '\',this.reply.value)">' + field("Nội dung trả lời", '<textarea name="reply" required>' + esc(t.reply) + '</textarea>') + '<div class="form-footer">' + btn("Đang xử lý", "markFeedback(\''+id+'\')", "secondary") + '<button class="btn">Gửi phản hồi</button></div></form>')
}
function markFeedback(id) {
    let t = state.tickets.find(x => x.id === id);
    t.status = "In Progress";
    audit("Tiếp nhận phản hồi " + id);
    closeModal();
    update("Đã cập nhật trạng thái.")
}
function replyFeedback(id, message) {
    let t = state.tickets.find(x => x.id === id);
    if (role !== "staff" || !message.trim())
        return;
    t.reply = message;
    t.status = "Replied";
    t.repliedDay = date();
    audit("Trả lời feedback " + id);
    closeModal();
    update("Đã gửi phản hồi.")
}
function kpi() {
    let a = state.orders.filter(o => o.approvedBy === "Bùi Mỹ Nguyên"), c = state.orders.filter(o => o.cancelBy === "staff"), completed = a.filter(o => o.status === "Completed" && o.paid), sales = completed.reduce((sum, o) => sum + o.total, 0);
    return h("Thống kê KPI – Bùi Mỹ Nguyên", "Chỉ số cá nhân của nhân viên duyệt đơn và xử lý phản hồi.") + metrics([["Đơn đã duyệt", a.length, "Đơn bạn đã xử lý"], ["Đơn đã hủy", c.length, "Đơn bạn đã xử lý"], ["Tỷ lệ hủy", a.length + c.length ? Math.round(c.length / (a.length + c.length) * 100) + "%" : "0%", "Trên đơn đã xử lý"], ["Doanh số ghi nhận", money(sales), "Đơn hoàn thành đã trả"]]) + '<div class="two section-gap"><section class="panel"><h3>Đơn theo kết quả xử lý</h3>' + barChart([["Đã duyệt", a.length], ["Đã hủy", c.length]]) + '</section><section class="panel"><h3>Phản hồi khách hàng</h3>' + barChart(["New", "In Progress", "Replied"].map(s => [statusNames[s], state.tickets.filter(t => t.status === s).length])) + '</section></div><section class="panel"><h3>Nhật ký thao tác</h3>' + (state.audit.length ? table(["Thời điểm", "Thao tác"], state.audit.map(a => [esc(a.at), esc(a.msg)])) : empty("Chưa có thao tác.")) + '</section>'
}
function logout() {
    fetch('../api/store/logout', {method: 'POST', credentials: 'same-origin'})
        .finally(() => {
            save();auth = false;activeAccountKey="";state=freshCustomerState();mockPaymentReady=false;
            window.location.href = '../faces/login.xhtml';
        });
}
function loginPage() {
    return '<div class="panel" style="max-width:520px;margin:40px auto;text-align:center">'
        + h("Đăng nhập để tiếp tục", "Bạn có thể xem toàn bộ sản phẩm tự do. Vui lòng đăng nhập hoặc đăng ký tài khoản để mua hàng và quản lý đơn.")
        + '<div class="form-footer" style="justify-content:center;gap:10px;flex-wrap:wrap;">'
        + btn('Đăng nhập ngay', "window.location.href='../faces/login.xhtml'", "primary")
        + btn('Đăng ký tài khoản', "window.location.href='../faces/register.xhtml'", "secondary")
        + btn('Quay lại xem sản phẩm', "go('catalog')", "outline")
        + '</div></div>';
}
dialog.addEventListener("cancel", e => {
    if (processing)
        e.preventDefault()
});
dialog.addEventListener("close", scheduleBanner);
async function bootstrapFromServer() {
    try {
        const res = await fetch('../api/store/bootstrap', {credentials: 'same-origin', cache: 'no-store'});
        if (res.ok) {
            const data = await res.json();
            if (Array.isArray(data.banners)) {
                adminBanners = data.banners;
            }
            if (Array.isArray(data.categories)) {
                liveCategories = data.categories;
            }
            if (Array.isArray(data.brands)) {
                liveBrands = data.brands;
            }
            if (Array.isArray(data.products)) {
                products = data.products;
            }
            if (Array.isArray(data.vouchers)) {
                vouchers = data.vouchers.map(v=>({...v,code:voucherCodeKey(v.code)}));
            }
            if(data.user && data.user.loggedIn){
                const accountId=data.user.accountId||data.user.username;
                const firstLoad=!serverUser.loggedIn||activeAccountKey!==USER_KEY+String(accountId);
                loadAccountState(accountId);
                const discarded=Array.isArray(data.products)?syncCartWithCatalog():0;
                serverUser=data.user;auth=true;
                voucherReady=Boolean(data.voucherReady);
                state.savedVouchers=voucherReady&&Array.isArray(data.savedVouchers)?data.savedVouchers.map(voucherCodeKey):[];
                if(state.voucher&&!findVoucher(state.voucher))state.voucher="";
                if(discarded)toast("Một số sản phẩm giỏ hàng cũ đã thay đổi. Vui lòng thêm lại sản phẩm.",true);
                state.profile={...state.profile,name:data.user.fullName||data.user.username||"",email:data.user.email||"",phone:data.user.phone||""};
                if(data.user.address&&!state.addresses.length)state.addresses=[{id:1,name:state.profile.name,phone:state.profile.phone,city:"",ward:"",street:data.user.address,def:true}];
                state.orders=Array.isArray(data.orders)?data.orders:[];
                mockPaymentReady=Boolean(data.mockPaymentReady);
                state.cards=mockPaymentReady&&Array.isArray(data.cards)?data.cards:[];
                state.transactions=mockPaymentReady&&Array.isArray(data.transactions)?data.transactions:[];
                const ledgerNotifications=state.transactions.filter(tx=>tx.amount!==0||tx.kind==="PAYMENT").map(tx=>({id:"LEDGER-"+tx.id,serverLedger:true,transaction:tx.id,order:tx.order||"",day:tx.day,text:tx.type+" "+money(Math.abs(tx.amount))+(tx.order?" · Đơn "+tx.order:"")}));
                state.notifications=[...state.notifications.filter(n=>!n.serverLedger),...ledgerNotifications].sort((a,b)=>String(b.day).localeCompare(String(a.day)));
                if(firstLoad){role=data.user.role==="staff"?"staff":"customer";page=role==="staff"?"approval":"catalog";}
                save();
            }else{
                serverUser={loggedIn:false,role:"guest",isAdmin:false,isStaff:false,fullName:""};
                auth=false;activeAccountKey="";mockPaymentReady=false;voucherReady=false;state=freshCustomerState();role="customer";page="catalog";
            }
        }
    } catch (e) {
        console.warn("Store bootstrap error:", e);
    }
    render();
}
bootstrapFromServer();
