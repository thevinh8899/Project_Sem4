"use strict";
const $ = id => document.getElementById(id);
const money = n => Number(n || 0).toLocaleString("vi-VN") + " ₫";
const esc = v => String(v ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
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
let vouchers = [{ code: "TECHZONE500", amount: 500000, min: 5000000, text: "Giảm 500.000 ₫ cho đơn từ 5.000.000 ₫" }, { code: "WELCOME100", amount: 100000, min: 1000000, text: "Giảm 100.000 ₫ cho đơn từ 1.000.000 ₫" }];
const seed = {
    profile: { name: "Bùi Mỹ Nguyên", email: "nguyen@example.com", phone: "0901234567", birth: "", gender: "" }, addresses: [{ id: 1, name: "Bùi Mỹ Nguyên", phone: "0901234567", city: "Cần Thơ", ward: "Ninh Kiều", street: "Đường 30/4", def: true }], cards: [{ id: 1, name: "Ví TechZone", last: "1234", balance: 30000000, def: true }], cart: [], orders: [
        { id: "TZ260012", items: [{ id: 3, variant: "128 GB / Xanh", qty: 1, price: 4990000 }], total: 4990000, discount: 0, status: "Pending", pay: "COD", paid: false, day: "2026-12-18", customer: "Bùi Mỹ Nguyên", address: "Đường 30/4, Cần Thơ" },
        { id: "TZ260008", items: [{ id: 6, variant: "Trắng", qty: 1, price: 390000 }], total: 390000, discount: 0, status: "Delivering", pay: "COD", paid: false, evidence: true, day: "2026-12-15", customer: "Bùi Mỹ Nguyên", address: "Đường 30/4, Cần Thơ" },
        { id: "TZ260003", items: [{ id: 5, variant: "Trắng", qty: 1, price: 3290000 }], total: 3190000, discount: 100000, status: "Completed", pay: "Ví TechZone", paid: true, day: "2026-11-24", customer: "Bùi Mỹ Nguyên", address: "Đường 30/4, Cần Thơ", transaction: "TX001", before: 33000000, after: 29810000 }
    ], reviews: [{ id: 1, product: 1, author: "Khách hàng TechZone", stars: 5, comment: "Máy đẹp, giao hàng nhanh.", visible: true, reply: "Cảm ơn bạn đã mua hàng tại TechZone!" }, { id: 2, product: 5, author: "Khách hàng TechZone", stars: 4, comment: "Âm thanh tốt, dễ sử dụng.", visible: true, reply: "" }], tickets: [{ id: "FB001", name: "Bùi Mỹ Nguyên", email: "nguyen@example.com", phone: "0901234567", subject: "Hỏi về chính sách bảo hành", message: "Cửa hàng hỗ trợ bảo hành trong bao lâu?", status: "New", reply: "", day: "2026-12-18" }], warranty: [], notifications: [], savedVouchers: [], transactions: [], audit: [], actor: { "status": "customer" }, voucher: ""
};
const KEY = "techzone-nguyen-ui-v2";
let state;
try {
    state = JSON.parse(localStorage.getItem(KEY)) || structuredClone(seed)
} catch {
    state = structuredClone(seed)
}
let serverUser = { loggedIn: false, role: "guest", isAdmin: false, isStaff: false, fullName: "" };
let liveCategories = [];
let liveBrands = [];
let role = "customer", page = "catalog", filter = { q: "", brand: "", cat: "", price: "", sort: "default" }, orderFilter = "", staffFilter = "Pending", period = "all", feedbackFilter = "", reviewFilter = "", auth = false, toastTimer, processing = false;
const app = $("app"), dialog = $("modal");
const pBy = id => products.find(p => String(p.id) === String(id)) || products[0];
const cardDefault = () => state.cards.find(c => c.def) || state.cards[0];
const addrDefault = () => state.addresses.find(a => a.def) || state.addresses[0];
const idGen = prefix => prefix + Date.now().toString().slice(-9) + Math.floor(Math.random() * 90 + 10);
function save() {
    try {
        localStorage.setItem(KEY, JSON.stringify(state))
    } catch {
    }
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
    state.audit.unshift({ at: new Date().toLocaleString("vi-VN"), msg });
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
const customerNav = [["catalog", "Sản phẩm"], ["cart", "Giỏ hàng"], ["orders", "Đơn hàng"], ["vouchers", "Voucher"], ["warranty", "Bảo hành"], ["statistics", "Thống kê"], ["feedback", "Liên hệ"], ["account", "Tài khoản"]];
const staffNav = [["approval", "Duyệt đơn hàng"], ["moderation", "Kiểm duyệt đánh giá"], ["staffFeedback", "Phản hồi khách hàng"], ["kpi", "Thống kê KPI"]];
function publicPage(dest) {
    if (processing)
        return;
    role = "customer";
    if (!auth) {
        go("catalog");
        return
    }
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
function render() {
    const nav = role === "staff" ? staffNav : customerNav, count = state.cart.reduce((a, b) => a + b.qty, 0);
    const oldScroll = app.querySelector?.('#nav-scroll')?.scrollLeft || 0;
    const restoreFocus = Boolean(document.activeElement?.classList?.contains('nav-tab'));
    const guestAllowed = page === "catalog" || page === "vouchers" || page === "feedback";
    let content;
    if (!auth && !guestAllowed)
        content = loginPage();
    else {
        const views = { catalog, cart, orders, vouchers: voucherPage, warranty, statistics, feedback, account, notifications, approval, moderation, staffFeedback, kpi };
        content = (views[page] || catalog)()
    }
    const viewKey = role + '|' + page + '|' + auth, enter = viewKey !== lastRenderedView;
    lastRenderedView = viewKey;
    const roleSwitcher = (serverUser.isAdmin || serverUser.isStaff)
        ? select("role", [["customer", "Khách hàng"], ["staff", "Nhân viên duyệt đơn"]], role, 'aria-label="Khu vực tài khoản" onchange="changeRole(this.value)"')
        : '';
    const adminBtn = (serverUser.isAdmin ? btn('Admin Portal', "window.location.href='../faces/admin/index.xhtml'", "outline small") : '')
        + ((serverUser.isAdmin || serverUser.isWarehouse) ? btn('Warehouse', "window.location.href='../faces/warehouse/index.xhtml'", "outline small") : '');
    const authButtons = auth
        ? '<span style="font-size:13px;font-weight:600;color:#1864AB;padding:0 6px;">' + esc(serverUser.fullName || state.profile.name) + '</span>'
        + (role === "customer" ? btn(uiIcon('bell') + ' Thông báo (' + state.notifications.length + ')', "go('notifications')", "outline small") + btn(uiIcon('cart') + ' Giỏ hàng (' + count + ')', "go('cart')", "primary small") : "")
        + btn(uiIcon('logout') + ' Đăng xuất', "logout()", "outline small")
        : btn(uiIcon('login') + ' Đăng nhập', "window.location.href='../faces/login.xhtml'", "outline small")
        + btn('Đăng ký', "window.location.href='../faces/register.xhtml'", "primary small");
    app.innerHTML = '<header class="store-header"><div class="top"><button type="button" class="brand" aria-label="TechZone – Trang chủ" onclick="go(\'' + (role === "staff" ? "approval" : "catalog") + '\')"><span class="brand-mark">T</span><span>TechZone</span></button><div class="top-actions">' + roleSwitcher + adminBtn + authButtons + '</div></div>' + navMarkup(nav) + '</header><main class="' + (enter ? 'page-enter' : '') + '">' + content + '</main>';
    enhanceMantine(app);
    mountFooter();
    wireNav(oldScroll, restoreFocus);
    wireBanner();
}
function accessoryPhoto(p) {
    return '<span class="accessory-photo" role="img" aria-label="' + esc(p.name) + '" style="--tile-x:' + ((p.tile % 4) * 100 / 3) + '%;--tile-y:' + (Math.floor(p.tile / 4) * 100 / 3) + '%"></span>'
}
function visual(p) {
    if (Number.isInteger(p.tile))
        return accessoryPhoto(p);
    if (p.image)
        return '<img class="product-image" src="' + esc(p.image) + '" alt="' + esc(p.name) + '" loading="lazy" decoding="async">';
    return p.type === "phone" ? '<div class="device back" style="--device:' + p.color + '"></div><div class="device front"></div>' : p.type === "earbuds" ? '<div class="earbuds"></div>' : '<div class="charger"></div>'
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
    const photo = variantPhotos[p.id]?.[p.variants.indexOf(variant)];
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
    const p = pBy(r.id);
    return '<div class="cart-product">' + variantVisual(p, r.variant) + '<div><strong>' + esc(p.name) + '</strong>' + (showVersion ? '<br><small>' + esc(r.variant) + '</small>' : '') + '</div></div>'
}
function rating(id) {
    let items = state.reviews.filter(x => x.product === id && x.visible && !x.deleted);
    return items.length ? (items.reduce((a, b) => a + b.stars, 0) / items.length).toFixed(1) + " (" + items.length + ")" : "Chưa có đánh giá"
}
function productCard(p) {
    let percent = Math.round((p.old - p.price) / p.old * 100);
    return '<article class="card"><button type="button" class="visual product-visual" aria-label="Xem chi tiết ' + esc(p.name) + '" onclick="detail(' + p.id + ')">' + (percent > 0 ? '<span class="discount">−' + percent + '%</span>' : '') + visual(p) + '</button><div class="card-body"><span class="tag">' + p.brand + '</span><h3>' + p.name + '</h3><small>' + p.spec + '</small><small class="stars">★ ' + rating(p.id) + '</small><div class="price">' + money(p.price) + ' <span class="old">' + money(p.old) + '</span></div><div class="actions">' + btn("Chi tiết", "detail(" + p.id + ")", "secondary") + btn("Thêm vào giỏ", "requestAddCart(" + p.id + ")", "primary") + '</div></div></article>'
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
function catalog() {
    let brandOpts = [["", "Tất cả"], ...(liveBrands.length ? liveBrands : Array.from(new Set(products.map(p => p.brand).filter(Boolean))))];
    let catNames = liveCategories.length ? liveCategories.map(c => c.name) : Array.from(new Set(products.map(p => p.cat).filter(Boolean)));
    let catOpts = [["", "Tất cả"], ...catNames];
    let shortcutCats = [["", "Tất cả"], ...catNames.slice(0, 6).map(c => [c, c])];
    let list = products.filter(p => p.name.toLowerCase().includes(filter.q.toLowerCase()) && (!filter.brand || p.brand === filter.brand) && (!filter.cat || p.cat === filter.cat) && (!filter.price || (filter.price === "low" ? p.price < 5000000 : filter.price === "mid" ? p.price >= 5000000 && p.price <= 15000000 : p.price > 15000000)));
    if (filter.sort === "asc")
        list.sort((a, b) => a.price - b.price);
    if (filter.sort === "desc")
        list.sort((a, b) => b.price - a.price);
    return bannerMarkup() + h("Danh sách sản phẩm", "Tìm kiếm và lọc theo nhu cầu của bạn.") + '<div class="layout" id="catalog-list"><aside class="panel"><h3>Bộ lọc sản phẩm</h3>' + field("Thương hiệu", select("brand", brandOpts, filter.brand, 'onchange="setFilter(\'brand\',this.value)"')) + field("Danh mục", select("cat", catOpts, filter.cat, 'onchange="setFilter(\'cat\',this.value)"')) + field("Mức giá", select("price", [["", "Tất cả"], ["low", "Dưới 5 triệu"], ["mid", "5 – 15 triệu"], ["high", "Trên 15 triệu"]], filter.price, 'onchange="setFilter(\'price\',this.value)"')) + btn("Xóa bộ lọc", "resetFilter()", "outline full") + '</aside><section><form class="filter-bar" onsubmit="event.preventDefault();setFilter(\'q\',this.q.value)"><input name="q" value="' + esc(filter.q) + '" placeholder="Tìm kiếm sản phẩm..."><button class="btn">Tìm kiếm</button>' + select("sort", [["default", "Mặc định"], ["asc", "Giá tăng dần"], ["desc", "Giá giảm dần"]], filter.sort, 'onchange="setFilter(\'sort\',this.value)"') + '</form><div class="catalog-shortcuts" aria-label="Danh mục sản phẩm">' + shortcutCats.map(([v, label]) => btn(label, "setFilter('cat','" + esc(v) + "')", filter.cat === v ? "primary small" : "outline small")).join("") + '</div><div class="results-info"><strong>' + list.length + ' sản phẩm</strong></div><div class="cards">' + list.map(productCard).join("") + '</div>' + (!list.length ? '<div class="panel">' + empty("Không tìm thấy sản phẩm phù hợp.") + '</div>' : '') + '</section></div>'
}
function setFilter(k, v) {
    filter[k] = v;
    render()
}
function resetFilter() {
    filter = { q: "", brand: "", cat: "", price: "", sort: "default" };
    render()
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
    openModal(p.name, '<div class="two"><div class="visual detail-visual" id="detail-product-image">' + variantVisual(p, p.variants[0]) + '</div><div><span class="tag">' + p.brand + '</span><p class="price section-gap">' + money(p.price) + '</p><p id="detail-product-spec" aria-live="polite">' + esc(variantSpec(p, p.variants[0])) + '</p><p class="muted">Còn ' + p.stock + ' sản phẩm</p><form class="section-gap" onsubmit="event.preventDefault();addCart(' + id + ',this.variant.value,Number(this.qty.value))">' + field("Phiên bản", select("variant", p.variants, p.variants[0], 'aria-label="Phiên bản" onchange="changeVariant(' + id + ',this.value)"')) + field("Số lượng", input("qty", 1, "number", 'required min="1" max="' + p.stock + '"')) + '<button class="btn full">Thêm vào giỏ hàng</button></form></div></div><h3 class="subtitle">Đánh giá sản phẩm · ' + rating(id) + '</h3>' + (reviews.length ? reviews.map(r => '<div class="list-row"><div><strong>' + esc(r.author) + '</strong><p class="stars">' + "★".repeat(r.stars) + '</p><p>' + esc(r.comment) + '</p>' + (r.reply ? '<p class="notice">TechZone: ' + esc(r.reply) + '</p>' : '') + '</div></div>').join("") : empty("Chưa có đánh giá.")))
}
function addCart(id, variant, qty) {
    if (!auth) {
        requireLoginModal("thêm sản phẩm vào giỏ hàng và đặt mua");
        return;
    }
    if (!Number.isInteger(qty) || qty < 1)
        return toast("Số lượng không hợp lệ.", true);
    let p = pBy(id);
    if (!p || !p.variants.includes(variant))
        return toast("Phiên bản không hợp lệ.", true);
    let total = state.cart.filter(x => x.id === id).reduce((a, b) => a + b.qty, 0);
    if (total + qty > p.stock)
        return toast("Số lượng vượt quá hàng còn trong kho.", true);
    let row = state.cart.find(x => x.id === id && x.variant === variant);
    if (row)
        row.qty += qty;
    else
        state.cart.push({ id, variant, qty, price: p.price });
    closeModal();
    update("Đã thêm sản phẩm vào giỏ hàng.")
}
function totals() {
    let sub = state.cart.reduce((a, b) => a + b.price * b.qty, 0), v = vouchers.find(v => v.code === state.voucher && sub >= (v.min || 0));
    let disc = 0;
    if (v) {
        if ((v.type === "PERCENT" || v.type === "ACCESSORY_BUNDLE") && Number(v.percent) > 0) {
            disc = Math.round(sub * Number(v.percent) / 100);
            if (Number(v.maxDiscount) > 0) disc = Math.min(disc, Number(v.maxDiscount));
        } else {
            disc = Number(v.amount) || 0;
        }
        disc = Math.min(disc, sub);
    }
    return { sub, discount: disc, total: Math.max(0, sub - disc), voucher: v }
}
function changeQty(i, v) {
    const r = state.cart[i], n = Number(v);
    if (!Number.isInteger(n) || n < 1 || n + state.cart.filter((x, j) => j !== i && x.id === r.id).reduce((a, b) => a + b.qty, 0) > pBy(r.id).stock) {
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
function applyVoucher(v) {
    let code = v.trim().toUpperCase(), entry = vouchers.find(x => x.code === code);
    if (!entry || totals().sub < entry.min)
        return toast("Voucher không hợp lệ hoặc chưa đạt đơn tối thiểu.", true);
    state.voucher = code;
    update("Đã áp dụng voucher.")
}
function cart() {
    let t = totals();
    return h("Giỏ hàng & Thanh toán", "Kiểm tra sản phẩm, địa chỉ giao hàng và phương thức thanh toán.") + (state.cart.length ? '<div class="split"><div><div class="panel"><h3>Sản phẩm trong giỏ hàng</h3>' + table(["Sản phẩm", "Đơn giá", "Số lượng", "Thành tiền", ""], state.cart.map((r, i) => [cartProduct(r), money(r.price), '<input class="quantity" type="number" min="1" max="' + pBy(r.id).stock + '" value="' + r.qty + '" aria-label="Số lượng" onchange="changeQty(' + i + ',this.value)">', money(r.price * r.qty), btn("Xóa", "removeCart(" + i + ")", "danger small")])) + '</div><div class="panel"><h3>Địa chỉ giao hàng</h3>' + (addrDefault() ? '<p><strong>' + esc(addrDefault().name) + '</strong> · ' + esc(addrDefault().phone) + '</p><p>' + esc(addressText(addrDefault())) + '</p>' : empty("Chưa có địa chỉ.")) + btn("Quản lý địa chỉ", "go(\'account\')", "secondary") + '</div></div><div class="panel"><h3>Tóm tắt đơn hàng</h3><form onsubmit="event.preventDefault();applyVoucher(this.code.value)">' + field("Mã voucher", input("code", state.voucher, "text", 'placeholder="Nhập mã voucher"')) + '<div class="actions">' + btn("Xóa mã", "state.voucher=\'\';update()", "outline small") + '<button class="btn small">Áp dụng</button></div></form><div class="summary-row"><span>Tạm tính</span><strong>' + money(t.sub) + '</strong></div><div class="summary-row"><span>Giảm giá</span><strong>−' + money(t.discount) + '</strong></div><div class="summary-row total"><span>Tổng thanh toán</span><span>' + money(t.total) + '</span></div>' + btn("Tiến hành đặt hàng", "checkout()", "primary full") + '<p class="notice">Chọn COD hoặc Ví TechZone khi đặt hàng.</p></div></div>' : '<div class="panel">' + empty("Giỏ hàng đang trống.") + '<div class="actions center">' + btn("Tiếp tục mua sắm", "go(\'catalog\')", "primary") + '</div></div>')
}
function addressText(a) {
    return [a.street, a.ward, a.city].filter(Boolean).join(", ")
}
function checkout() {
    if (!state.addresses.length) {
        toast("Thêm địa chỉ giao hàng trước.", true);
        go("account");
        return
    }
    const t = totals();
    openModal("Xác nhận đặt hàng", '<form onsubmit="event.preventDefault();placeOrder(this)">' + field("Địa chỉ nhận hàng", select("address", state.addresses.map(a => [a.id, a.name + " · " + addressText(a)]), addrDefault().id)) + field("Phương thức thanh toán", select("method", [["COD", "Thanh toán khi nhận hàng (COD)"], ["Ví TechZone", "Ví TechZone – thanh toán nội bộ"]], "COD")) + field("Ví thanh toán (nếu thanh toán nội bộ)", select("card", state.cards.length ? state.cards.map(c => [c.id, c.name + " •••• " + c.last + " · " + money(c.balance)]) : [["", "Chưa có ví thanh toán"]], cardDefault()?.id)) + '<div class="summary-row total"><span>Tổng thanh toán</span><span>' + money(t.total) + '</span></div><div class="form-footer"><button class="btn" id="pay-btn">Đặt hàng</button></div><p class="notice" id="pay-status">Đơn hàng tại đây không phát sinh giao dịch tiền thật.</p></form>')
}
async function placeOrder(form) {
    if (processing || !state.cart.length)
        return;
    let method = form.method.value, t = totals(), address = state.addresses.find(a => String(a.id) === form.address.value), card = state.cards.find(c => String(c.id) === form.card.value);
    if (!address)
        return toast("Vui lòng chọn địa chỉ.", true);
    if (method === "Ví TechZone" && (!card || card.balance < t.total)) {
        toast("Không đủ số dư khả dụng. Vui lòng bổ sung số dư ví.", true);
        return
    }
    processing = true;
    let button = $("pay-btn");
    button.disabled = true;
    $("pay-status").textContent = "Đang lưu đơn hàng vào SQL Server…";

    try {
        const itemsStr = state.cart.map(r => {
            const prod = pBy(r.id);
            return (prod && prod.code ? prod.code : String(r.id)) + ":" + r.qty;
        }).join(",");
        const params = new URLSearchParams();
        params.append("address", addressText(address));
        params.append("method", method);
        params.append("voucherCode", t.voucher ? t.voucher.code : "");
        params.append("items", itemsStr);

        const res = await fetch("../api/store/orders", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: params.toString()
        });
        const data = await res.json();
        if (!res.ok || !data.ok) {
            processing = false;
            button.disabled = false;
            $("pay-status").textContent = data.error || "Không thể đặt hàng.";
            toast(data.error || "Không thể đặt hàng.", true);
            return;
        }

        if (method === "Ví TechZone" && card) {
            const before = card.balance;
            card.balance -= data.total;
            state.transactions.unshift({ id: idGen("TX"), type: "Thanh toán", amount: -data.total, before, after: card.balance, day: date(), order: data.orderId });
        }
        state.notifications.unshift({ id: idGen("NT"), text: "Đặt hàng thành công: " + data.orderId, order: data.orderId, day: date() });
        state.cart = [];
        state.voucher = "";
        processing = false;
        save();
        closeModal();
        await bootstrapFromServer();
        go("orders");
        toast("Đặt hàng thành công (đã lưu SQL Server): " + data.orderId);
    } catch (err) {
        processing = false;
        button.disabled = false;
        $("pay-status").textContent = "Lỗi kết nối máy chủ.";
        toast("Lỗi kết nối máy chủ khi đặt hàng.", true);
    }
}
const statusNames = { "Pending": "Chờ duyệt", "Awaiting Dispatch": "Chờ xuất kho", "Delivering": "Đang giao", "Completed": "Hoàn thành", "Cancelled": "Đã hủy", New: "Mới", "In Progress": "Đang xử lý", Replied: "Đã phản hồi", "Pending Reception": "Chờ tiếp nhận", "Accepted for Reception": "Đã tiếp nhận", Rejected: "Từ chối" };
function badge(s) {
    return '<span class="status ' + (["Completed", "Replied", "Accepted for Reception"].includes(s) ? "good" : ["Cancelled", "Rejected"].includes(s) ? "bad" : s === "Pending" || s === "New" ? "warn" : "") + '">' + esc(statusNames[s] || s) + '</span>'
}
function findOrder(id) {
    return state.orders.find(x => x.id === id)
}
function orders() {
    const rows = state.orders.filter(o => !orderFilter || o.status === orderFilter);
    return h("Đơn hàng của tôi", "Xem chi tiết, theo dõi giao hàng, hủy đơn hoặc xác nhận đã nhận hàng.") + '<div class="panel"><div class="filter-bar">' + select("status", [["", "Tất cả trạng thái"], ...["Pending", "Awaiting Dispatch", "Delivering", "Completed", "Cancelled"].map(s => [s, statusNames[s]])], orderFilter, 'onchange="orderFilter=this.value;render()"') + '</div>' + (rows.length ? table(["Mã đơn", "Ngày đặt", "Tổng tiền", "Thanh toán", "Trạng thái", "Thao tác"], rows.map(o => ['<strong>' + o.id + '</strong>', o.day, money(o.total), o.paid ? '<span class="status good">Đã thanh toán</span>' : o.status === "Cancelled" && o.refund ? '<span class="status good">Đã hoàn tiền</span>' : 'Chưa thanh toán', badge(o.status), btn("Chi tiết", "orderDetail(\'" + o.id + "\')", "secondary small")])) : empty("Không có đơn hàng.")) + '</div>'
}
function orderDetail(id) {
    let o = findOrder(id);
    if (!o)
        return;
    const rows = o.items.map(r => [cartProduct(r, false), esc(r.variant), r.qty, money(r.qty * r.price)]);
    let actions = role === "staff" && o.status === "Pending" ? btn("Xác minh / duyệt", "verifyOrder('" + id + "')", "primary") + btn("Hủy đơn", "cancelPrompt('" + id + "')", "danger") : role === "customer" ? (o.status === "Pending" ? btn("Hủy đơn", "cancelPrompt('" + id + "')", "danger") : o.status === "Delivering" ? btn("Xác nhận đã nhận", "receiptPrompt('" + id + "')", "primary") : o.status === "Completed" ? btn("Viết đánh giá", "reviewPrompt('" + id + "')", "secondary") + btn("Phiếu bán hàng", "salesReceipt('" + id + "')", "primary") : "") : "";
    openModal("Chi tiết đơn " + id, '<div class="two"><div><p><strong>Khách hàng:</strong> ' + esc(o.customer) + '</p><p><strong>Địa chỉ:</strong> ' + esc(o.address) + '</p><p><strong>Ngày đặt:</strong> ' + o.day + '</p></div><div><p><strong>Trạng thái:</strong> ' + badge(o.status) + '</p><p><strong>Phương thức:</strong> ' + o.pay + '</p><p><strong>Thanh toán:</strong> ' + (o.paid ? "Đã thanh toán" : o.refund ? "Đã hoàn tiền" : "Chưa thanh toán") + '</p></div></div><h3 class="subtitle">Sản phẩm</h3>' + table(["Sản phẩm", "Phiên bản", "SL", "Thành tiền"], rows) + '<div class="summary-row"><span>Voucher</span><span>−' + money(o.discount) + '</span></div><div class="summary-row total"><span>Tổng thanh toán</span><span>' + money(o.total) + '</span></div>' + (o.transaction ? '<p class="notice">Mã giao dịch ' + o.transaction + ' · Số dư ' + money(o.before) + ' → ' + money(o.after) + '</p>' : '') + '<h3 class="subtitle">Tiến trình</h3><div class="timeline"><p>✓ Đã đặt đơn – ' + o.day + '</p><p>' + (o.status === "Cancelled" ? "Đã hủy: " + esc(o.cancelReason || "") : "Hiện tại: " + statusNames[o.status]) + '</p>' + (o.note ? '<p>Ghi chú xác minh: ' + esc(o.note) + '</p>' : '') + '</div><div class="actions center">' + actions + '</div>')
}
function cancelPrompt(id) {
    openModal("Hủy đơn " + id, '<form onsubmit="event.preventDefault();cancelOrder(\'' + id + '\',this.reason.value)">' + field("Lý do hủy", '<textarea name="reason" required placeholder="Nhập lý do..."></textarea>') + '<div class="form-footer"><button class="btn danger">Xác nhận hủy</button></div></form>')
}
async function syncOrderStatusServer(orderId, status, note) {
    try {
        const params = new URLSearchParams();
        params.append("orderId", orderId);
        params.append("status", status);
        if (note) params.append("note", note);
        await fetch("../api/store/orders/status", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: params.toString()
        });
    } catch (e) {
        console.warn("syncOrderStatusServer error:", e);
    }
}
async function cancelOrder(id, reason) {
    let o = findOrder(id);
    if (!o || o.status !== "Pending" || !reason.trim())
        return toast("Chỉ được hủy đơn chờ duyệt và phải có lý do.", true);
    await syncOrderStatusServer(id, "Cancelled", reason);
    o.status = "Cancelled";
    o.cancelReason = reason;
    o.cancelBy = role;
    if (o.pay === "Ví TechZone" && o.paid) {
        let c = state.cards.find(c => c.id === o.cardId);
        if (c) {
            let before = c.balance;
            c.balance += o.total;
            state.transactions.unshift({ id: idGen("TX"), type: "Hoàn tiền", amount: o.total, before, after: c.balance, day: date(), order: o.id });
            o.refund = true;
            o.paid = false
        } else {
            o.refundPending = true
        }
    }
    state.notifications.unshift({ id: idGen("NT"), text: "Đơn " + id + " đã hủy", order: id, day: date() });
    audit("Hủy đơn " + id + " bởi " + role);
    closeModal();
    await bootstrapFromServer();
    toast("Đã hủy đơn hàng và hoàn tồn kho.");
}
function receiptPrompt(id) {
    openModal("Xác nhận nhận hàng", '<form onsubmit="event.preventDefault();completeOrder(\'' + id + '\',this.received.checked)"><p class="notice">Chỉ xác nhận khi đã thực sự nhận được hàng.</p><label><input type="checkbox" name="received" required> Tôi đã nhận đúng sản phẩm.</label><div class="form-footer"><button class="btn">Xác nhận</button></div></form>')
}
async function completeOrder(id, received) {
    let o = findOrder(id);
    if (!o || !received)
        return toast("Không đủ điều kiện xác nhận nhận hàng.", true);
    await syncOrderStatusServer(id, "Completed", "Khách xác nhận đã nhận");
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
    state.reviews.unshift({ id: Date.now(), order: id, product: pid, author: state.profile.name, stars: Number(f.stars.value), comment: f.comment.value, visible: true, reply: "", photo: f.photo.files[0]?.name || "" });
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
    const url = URL.createObjectURL(new Blob([content], { type: "text/plain;charset=utf-8" })), a = document.createElement("a");
    a.href = url;
    a.download = o.receipt + ".txt";
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000)
}
function voucherPage() {
    return h("Kho voucher", "Lưu voucher và áp dụng khi thanh toán đơn đủ điều kiện.") + '<div class="two">' + vouchers.map(v => '<article class="voucher"><span class="tag">Voucher mua sắm</span><strong>' + v.code + '</strong><p>' + v.text + '</p><div class="actions">' + btn(state.savedVouchers.includes(v.code) ? "Đã lưu" : "Lưu voucher", "saveVoucher(\''+v.code+'\')", "primary", state.savedVouchers.includes(v.code) ? "disabled" : "") + btn("Dùng khi thanh toán", "useVoucher(\''+v.code+'\')", "secondary") + '</div></article>').join("") + '</div>'
}
function saveVoucher(code) {
    if (!auth) {
        requireLoginModal("lưu voucher vào tài khoản");
        return;
    }
    if (!state.savedVouchers.includes(code))
        state.savedVouchers.push(code);
    update("Đã lưu voucher.")
}
function useVoucher(code) {
    if (!auth) {
        requireLoginModal("áp dụng voucher và mua hàng");
        return;
    }
    go("cart");
    applyVoucher(code)
}
function account() {
    let p = state.profile, card = cardDefault();
    return h("Tài khoản của tôi", "Quản lý hồ sơ, địa chỉ nhận hàng và ví thanh toán.") + '<div class="two"><section class="panel"><h3>Thông tin cá nhân</h3><form onsubmit="event.preventDefault();saveProfile(this)">' + field("Họ và tên", input("name", p.name, "text", "required")) + field("Email", input("email", p.email, "email", "required")) + field("Số điện thoại", input("phone", p.phone, "tel", 'required pattern="[0-9+ ]{8,15}"')) + field("Ngày sinh", input("birth", p.birth, "date")) + field("Giới tính", select("gender", [["", "Chọn"], "Nam", "Nữ", "Khác"], p.gender)) + '<div class="form-footer"><button class="btn">Lưu hồ sơ</button>' + btn("Đổi mật khẩu", "passwordPrompt()", "secondary") + '</div></form></section><section class="panel"><h3>Sổ địa chỉ</h3>' + state.addresses.map(a => '<div class="list-row"><div><strong>' + esc(a.name) + '</strong> ' + (a.def ? '<span class="tag">Mặc định</span>' : '') + '<p>' + esc(a.phone) + '</p><p>' + esc(addressText(a)) + '</p><div class="actions">' + btn("Sửa", "addressPrompt(" + a.id + ")", "secondary small") + btn("Đặt mặc định", "defaultAddress(" + a.id + ")", "outline small") + btn("Xóa", "deleteAddress(" + a.id + ")", "danger small") + '</div></div></div>').join("") + btn("+ Thêm địa chỉ", "addressPrompt()", "primary full") + '</section></div><div class="two"><section class="panel"><h3>Ví TechZone</h3>' + (card ? '<div class="wallet"><small>' + esc(card.name) + ' · •••• ' + esc(card.last) + '</small><strong>' + money(card.balance) + '</strong><small>Số dư nội bộ · Không giao dịch tiền thật</small></div>' : '<p class="notice">Chưa có ví thanh toán.</p>') + state.cards.map(c => '<div class="list-row"><div><strong>' + esc(c.name) + ' •••• ' + esc(c.last) + '</strong><p>' + money(c.balance) + ' ' + (c.def ? '<span class="tag">Mặc định</span>' : '') + '</p></div><div class="actions">' + btn("Mặc định", "defaultCard(" + c.id + ")", "outline small") + btn("Gỡ", "removeCard(" + c.id + ")", "danger small") + '</div></div>').join("") + '<div class="actions section-gap">' + btn("+ Thêm ví", "cardPrompt()", "secondary") + btn("Bổ sung số dư", "topupPrompt()", "primary", card ? "" : "disabled") + '</div></section><section class="panel"><h3>Lịch sử giao dịch</h3>' + (state.transactions.length ? table(["Loại", "Số tiền", "Số dư sau"], state.transactions.map(t => [esc(t.type), money(t.amount), money(t.after)])) : empty("Chưa có giao dịch mới.")) + '</section></div>'
}
async function saveProfile(f) {
    state.profile = { name: f.name.value.trim(), email: f.email.value, phone: f.phone.value, birth: f.birth.value, gender: f.gender.value };
    try {
        const params = new URLSearchParams();
        params.append("name", state.profile.name);
        params.append("email", state.profile.email);
        params.append("phone", state.profile.phone);
        if (addrDefault()) params.append("address", addressText(addrDefault()));
        await fetch("../api/store/profile", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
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
    let a = { id: id || Date.now(), name: f.name.value, phone: f.phone.value, city: f.city.value, ward: f.ward.value, street: f.street.value, def: f.def.checked || state.addresses.length === 0 };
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
function cardPrompt() {
    openModal("Thêm ví thanh toán", '<p class="notice">Ví nội bộ không liên kết với tài khoản ngân hàng. Không nhập thông tin thẻ thật.</p><form onsubmit="event.preventDefault();addCard(this.bank.value)">' + field("Loại ví", select("bank", ["Ví TechZone", "Ví TechZone Plus"])) + '<div class="form-footer"><button class="btn">Thêm ví</button></div></form>')
}
function addCard(bank) {
    state.cards.push({ id: Date.now(), name: bank, last: String(Math.floor(1000 + Math.random() * 9000)), balance: 0, def: !state.cards.length });
    closeModal();
    update("Đã thêm ví thanh toán.")
}
function defaultCard(id) {
    state.cards.forEach(c => c.def = c.id === id);
    update("Đã chọn ví mặc định.")
}
function removeCard(id) {
    if (state.orders.some(o => o.cardId === id && o.status === "Pending" && o.paid))
        return toast("Ví còn đơn hàng thanh toán trước đang chờ duyệt, chưa thể xóa.", true);
    if (!confirm("Bạn muốn xóa ví này?"))
        return;
    state.cards = state.cards.filter(c => c.id !== id);
    if (state.cards.length && !state.cards.some(c => c.def))
        state.cards[0].def = true;
    update("Đã xóa ví.")
}
function topupPrompt() {
    openModal("Bổ sung số dư ví", '<form onsubmit="event.preventDefault();topup(this)">' + field("Ví thanh toán", select("card", state.cards.map(c => [c.id, c.name + " •••• " + c.last]), cardDefault()?.id)) + field("Số tiền bổ sung", select("amount", [1000000, 5000000, 10000000, 20000000].map(v => [v, money(v)]))) + '<p class="notice">Số dư chỉ dùng trong hệ thống nội bộ; không chuyển tiền thật.</p><div class="form-footer"><button class="btn">Xác nhận nạp</button></div></form>')
}
function topup(f) {
    const c = state.cards.find(c => String(c.id) === f.card.value), amount = Number(f.amount.value);
    if (!c || ![1000000, 5000000, 10000000, 20000000].includes(amount))
        return toast("Thông tin không hợp lệ.", true);
    let t = { id: idGen("TX"), type: "Bổ sung số dư", amount, before: c.balance, after: c.balance + amount, day: date() };
    c.balance = t.after;
    state.transactions.unshift(t);
    state.notifications.unshift({ id: idGen("NT"), text: "Đã bổ sung số dư " + money(amount), transaction: t.id, day: date() });
    closeModal();
    update("Đã bổ sung: " + money(amount))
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
    state.warranty.unshift({ id: idGen("WR"), order, product, type: f.type.value, imei: f.imei?.value || "", issue: f.issue.value, evidence: f.evidence.files[0]?.name || "", status: "Pending Reception", day: date() });
    closeModal();
    update("Đã gửi yêu cầu, chờ bộ phận bảo hành tiếp nhận.")
}
function warrantyDetail(id) {
    const t = state.warranty.find(x => x.id === id);
    openModal("Yêu cầu " + id, '<p><strong>Đơn hàng:</strong> ' + t.order + '</p><p><strong>Sản phẩm:</strong> ' + pBy(t.product).name + '</p><p><strong>Trạng thái:</strong> ' + badge(t.status) + '</p><p><strong>Vấn đề:</strong> ' + esc(t.issue) + '</p>' + (t.imei ? '<p>IMEI: ' + esc(t.imei) + '</p>' : '') + (t.evidence ? '<p>Tệp đính kèm: ' + esc(t.evidence) + '</p>' : '') + '<p class="notice">Bộ phận bảo hành sẽ kiểm tra yêu cầu.</p>')
}
function feedback() {
    return h("Liên hệ & Phản hồi", "Gửi yêu cầu hỗ trợ và theo dõi phản hồi của TechZone.") + '<div class="two"><section class="panel"><h3>Gửi phản hồi</h3><form onsubmit="event.preventDefault();submitFeedback(this)">' + field("Họ tên", input("name", state.profile.name, "text", "required")) + field("Email", input("email", state.profile.email, "email", "required")) + field("Điện thoại", input("phone", state.profile.phone, "tel", "required")) + field("Tiêu đề", input("subject", "", "text", "required")) + field("Nội dung", '<textarea name="message" required></textarea>') + '<div class="form-footer"><button class="btn">Gửi phản hồi</button></div></form></section><section class="panel"><h3>Thông tin cửa hàng</h3><p><strong>TechZone – Mobile Phone & Accessories</strong></p><p class="section-gap">Gửi yêu cầu hỗ trợ qua biểu mẫu liên hệ và theo dõi phản hồi trong tài khoản của bạn.</p><h3 class="subtitle">Câu hỏi thường gặp</h3><details><summary>Thanh toán như thế nào?</summary><p>Chọn COD hoặc Ví TechZone khi đặt hàng.</p></details><details><summary>Hủy đơn hàng?</summary><p>Chỉ có thể hủy đơn ở trạng thái Chờ duyệt.</p></details><details><summary>Gửi yêu cầu bảo hành?</summary><p>Vào mục Bảo hành và chọn đơn đã hoàn thành.</p></details></section></div><section class="panel"><h3>Phản hồi của tôi</h3>' + state.tickets.map(t => '<div class="list-row"><div><strong>' + esc(t.subject) + '</strong> ' + badge(t.status) + '<p>' + esc(t.message) + '</p>' + (t.reply ? '<p class="notice">TechZone: ' + esc(t.reply) + '</p>' : '') + '</div><small>' + t.day + '</small></div>').join("") + '</section>'
}
function submitFeedback(f) {
    let t = { id: idGen("FB"), name: f.name.value, email: f.email.value, phone: f.phone.value, subject: f.subject.value, message: f.message.value, status: "New", reply: "", day: date() };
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
    return h("Thống kê mua sắm cá nhân", "Chỉ tính chi tiêu từ đơn hoàn thành và đã thanh toán.") + '<div class="panel"><div class="filter-bar"><label>Kỳ thống kê</label>' + select("period", [["all", "Tất cả"], ...Array.from(new Set(state.orders.map(o => (o.completedDay || o.day).slice(0, 7)))).map(m => [m, m])], period, 'onchange="period=this.value;render()"') + '</div>' + metrics([["Tổng chi tiêu", money(spent), "Đơn hoàn thành"], ["Đơn mua hàng", all.length, "Trong kỳ"], ["Tiết kiệm voucher", money(saved), "Đơn hoàn thành"], ["Điểm tích lũy", Math.floor(spent / 10000), "10.000 ₫ = 1 điểm"]]) + '</div><div class="two"><section class="panel"><h3>Chi tiêu theo tháng</h3>' + barChart(bars.length ? bars : [["Không có dữ liệu", 0]], n => (n / 1000000).toFixed(1) + " tr") + '</section><section class="panel"><h3>Đơn hàng theo trạng thái</h3>' + barChart(["Pending", "Awaiting Dispatch", "Delivering", "Completed", "Cancelled"].map(s => [statusNames[s], all.filter(o => o.status === s).length])) + '</section></div>'
}
function approval() {
    let list = state.orders.filter(o => !staffFilter || o.status === staffFilter);
    return h("Xác minh và duyệt đơn hàng", "Theo dõi và xử lý các đơn hàng đang chờ duyệt.") + metrics([["Chờ duyệt", state.orders.filter(o => o.status === "Pending").length, "Cần xử lý"], ["Chờ xuất kho", state.orders.filter(o => o.status === "Awaiting Dispatch").length, "Đã chuyển kho"], ["Hoàn thành", state.orders.filter(o => o.status === "Completed").length, "Đã xử lý xong"], ["Đã hủy", state.orders.filter(o => o.status === "Cancelled").length, "Tất cả đơn"]]) + '<section class="panel section-gap"><h3>Danh sách đơn hàng</h3><div class="filter-bar">' + select("status", [["", "Tất cả"], ...["Pending", "Awaiting Dispatch", "Delivering", "Completed", "Cancelled"].map(s => [s, statusNames[s]])], staffFilter, 'onchange="staffFilter=this.value;render()"') + '</div>' + (list.length ? table(["Mã đơn", "Khách hàng", "Ngày", "Tổng tiền", "Thanh toán", "Trạng thái", "Thao tác"], list.map(o => ['<strong>' + o.id + '</strong>', esc(o.customer), o.day, money(o.total), o.pay + (o.paid ? " · Đã trả" : ""), badge(o.status), '<div class="actions">' + btn("Chi tiết", "orderDetail(\'" + o.id + "\')", "outline small") + (o.status === "Pending" ? btn("Duyệt", "verifyOrder(\'" + o.id + "\')", "primary small") : "") + '</div>'])) : empty("Không có đơn hàng trong trạng thái này.")) + '</section>'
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
    await syncOrderStatusServer(id, "Awaiting Dispatch", f.note.value);
    o.status = "Awaiting Dispatch";
    o.note = f.note.value;
    o.approvedBy = serverUser.fullName || state.profile.name;
    o.approvedDay = date();
    state.notifications.unshift({ id: idGen("NT"), text: "Đơn " + id + " đã được duyệt", order: id, day: date() });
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
    fetch('../api/store/logout', { method: 'POST', credentials: 'same-origin' })
        .finally(() => {
            auth = false;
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
        const res = await fetch('../api/store/bootstrap', { credentials: 'same-origin', cache: 'no-store' });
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
            if (Array.isArray(data.products) && data.products.length > 0) {
                products = data.products;
            }
            if (Array.isArray(data.vouchers)) {
                vouchers = data.vouchers;
            }
            if (data.user && data.user.loggedIn) {
                const firstLoad = !serverUser.loggedIn;
                serverUser = data.user;
                auth = true;
                state.profile = {
                    name: data.user.fullName || data.user.username,
                    email: data.user.email || "",
                    phone: data.user.phone || "",
                    birth: "",
                    gender: ""
                };
                if (data.user.address) {
                    state.addresses = [{ id: 1, name: state.profile.name, phone: state.profile.phone, city: "", ward: "", street: data.user.address, def: true }];
                }
                if (Array.isArray(data.orders)) {
                    state.orders = data.orders;
                }
                if (firstLoad) {
                    role = data.user.role === "staff" ? "staff" : "customer";
                    page = role === "staff" ? "approval" : "catalog";
                }
                save();
            } else {
                serverUser = { loggedIn: false, role: "guest", isAdmin: false, isStaff: false, fullName: "" };
                auth = false;
                role = "customer";
                page = "catalog";
            }
        }
    } catch (e) {
        console.warn("Store bootstrap error:", e);
    }
    render();
}
bootstrapFromServer();
