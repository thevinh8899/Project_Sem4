/* ==========================================================================
   TECHZONE STORE — Admin UI Interactions, Image Fallback & Chart.js
   ========================================================================== */

function toggleSidebar() {
    const shell = document.getElementById('appShell');
    if (!shell) return;
    if (window.innerWidth <= 992) {
        shell.classList.toggle('mobile-open');
    } else {
        shell.classList.toggle('sidebar-collapsed');
        localStorage.setItem('tz_sidebar_collapsed', shell.classList.contains('sidebar-collapsed') ? '1' : '0');
    }
}

function toggleUserDropdown(event) {
    if (event) event.stopPropagation();
    const dd = document.getElementById('userDropdown');
    if (dd) dd.classList.toggle('open');
}

document.addEventListener('click', function () {
    const dd = document.getElementById('userDropdown');
    if (dd) dd.classList.remove('open');
});

function handleBrokenImg(img) {
    if (!img || img.dataset.fallbackApplied) return;
    img.dataset.fallbackApplied = '1';
    const box = document.createElement('span');
    box.className = 'm-thumb-placeholder';
    box.innerHTML = '<i class="ti ti-device-mobile"></i>';
    img.replaceWith(box);
}

function confirmAction(message) {
    return window.confirm(message);
}

function guardBrokenImages(root) {
    (root || document).querySelectorAll('img.m-thumb').forEach(function (img) {
        if (img.dataset.guardAttached) return;
        img.dataset.guardAttached = '1';
        img.addEventListener('error', function () { handleBrokenImg(img); });
        if (img.complete && img.naturalWidth === 0) {
            handleBrokenImg(img);
        }
    });
}

function applyDynamicDataStyles(root) {
    const scope = root || document;
    scope.querySelectorAll('[data-width]').forEach(function (el) {
        const val = parseFloat(el.dataset.width);
        if (!isNaN(val)) el.style.width = val + '%';
    });
    scope.querySelectorAll('[data-bg]').forEach(function (el) {
        if (el.dataset.bg) el.style.background = el.dataset.bg;
    });
}

document.addEventListener('DOMContentLoaded', function () {
    const shell = document.getElementById('appShell');
    if (shell && window.innerWidth > 992 && localStorage.getItem('tz_sidebar_collapsed') === '1') {
        shell.classList.add('sidebar-collapsed');
    }

    guardBrokenImages(document);
    applyDynamicDataStyles(document);
    initDashboardCharts();
    initSmoothAdminNavigation();
});

/* ==========================================================================
   SMOOTH PJAX NAVIGATION (No full page reload when switching Admin sections)
   ========================================================================== */

let admNavAbortController = null;

function setTopProgress(state) {
    const bar = document.getElementById('admTopProgress');
    if (!bar) return;
    if (state === 'start') {
        bar.classList.remove('done');
        bar.classList.add('loading');
    } else {
        bar.classList.remove('loading');
        bar.classList.add('done');
        setTimeout(function () { bar.classList.remove('done'); }, 260);
    }
}

function updateActiveSidebarLink(targetUrl) {
    const u = new URL(targetUrl, window.location.origin);
    const path = u.pathname;
    const hash = u.hash || '';
    document.querySelectorAll('.adm-sidebar .adm-nav-item').forEach(function (item) {
        const href = item.getAttribute('href');
        if (!href) return;
        const itemUrl = new URL(href, window.location.origin);
        let active = false;
        if (hash === '#reportsSection') {
            active = itemUrl.hash === '#reportsSection';
        } else if (path.endsWith('/admin/product-form.xhtml')) {
            active = itemUrl.pathname.endsWith('/admin/products.xhtml') && !itemUrl.hash;
        } else {
            active = itemUrl.pathname === path && !itemUrl.hash;
        }
        item.classList.toggle('active', active);
    });
}

function executeInjectedScripts(container) {
    if (!container) return;
    container.querySelectorAll('script').forEach(function (oldScript) {
        const newScript = document.createElement('script');
        Array.from(oldScript.attributes).forEach(function (attr) {
            newScript.setAttribute(attr.name, attr.value);
        });
        newScript.textContent = oldScript.textContent;
        oldScript.parentNode.replaceChild(newScript, oldScript);
    });
}

async function admNavigate(url, pushHistory) {
    if (pushHistory === undefined) pushHistory = true;
    const target = new URL(url, window.location.origin);
    const current = new URL(window.location.href);

    // Same page, only hash change -> smooth scroll directly
    if (target.pathname === current.pathname && target.search === current.search && target.hash) {
        if (pushHistory) history.pushState({ pjaxUrl: target.href }, '', target.href);
        updateActiveSidebarLink(target.href);
        const anchor = document.getElementById(target.hash.slice(1));
        if (anchor) anchor.scrollIntoView({ behavior: 'smooth', block: 'start' });
        return;
    }

    const mainEl = document.getElementById('admMainContent');
    if (!mainEl) {
        window.location.href = target.href;
        return;
    }

    if (admNavAbortController) admNavAbortController.abort();
    admNavAbortController = new AbortController();

    setTopProgress('start');
    mainEl.classList.add('adm-content-fading');

    try {
        const resp = await fetch(target.href, {
            method: 'GET',
            credentials: 'same-origin',
            headers: { 'X-Requested-With': 'TechZonePJAX' },
            signal: admNavAbortController.signal
        });

        // If redirected outside /admin/ (e.g., session expired -> login.xhtml), do full redirect
        const finalUrl = new URL(resp.url || target.href, window.location.origin);
        if (!finalUrl.pathname.includes('/admin/')) {
            window.location.href = finalUrl.href;
            return;
        }
        if (!resp.ok) {
            window.location.href = target.href;
            return;
        }

        const html = await resp.text();
        const doc = new DOMParser().parseFromString(html, 'text/html');
        const nextMain = doc.getElementById('admMainContent');
        if (!nextMain) {
            window.location.href = target.href;
            return;
        }

        // Destroy old charts before swapping DOM
        if (revChartInstance) { revChartInstance.destroy(); revChartInstance = null; }
        if (brandChartInstance) { brandChartInstance.destroy(); brandChartInstance = null; }
        if (orderChartInstance) { orderChartInstance.destroy(); orderChartInstance = null; }

        // Swap only the main workspace & page-specific scripts (Header & Sidebar stay untouched!)
        mainEl.innerHTML = nextMain.innerHTML;
        if (doc.title) document.title = doc.title;

        const curScripts = document.getElementById('admPageScripts');
        const nextScripts = doc.getElementById('admPageScripts');
        if (curScripts && nextScripts) {
            curScripts.innerHTML = nextScripts.innerHTML;
            executeInjectedScripts(curScripts);
        }

        if (pushHistory) {
            history.pushState({ pjaxUrl: target.href }, '', target.href);
        }
        updateActiveSidebarLink(target.href);

        // Close mobile sidebar / dropdown if open
        const shell = document.getElementById('appShell');
        if (shell) shell.classList.remove('mobile-open');
        const dd = document.getElementById('userDropdown');
        if (dd) dd.classList.remove('open');

        guardBrokenImages(mainEl);
        applyDynamicDataStyles(mainEl);
        initDashboardCharts();

        // Smooth enter animation & scroll position
        mainEl.classList.remove('adm-content-fading');
        mainEl.classList.remove('adm-content-enter');
        void mainEl.offsetWidth;
        mainEl.classList.add('adm-content-enter');

        if (target.hash) {
            const anchor = document.getElementById(target.hash.slice(1));
            if (anchor) {
                anchor.scrollIntoView({ behavior: 'smooth', block: 'start' });
            } else {
                window.scrollTo({ top: 0, behavior: 'auto' });
            }
        } else {
            window.scrollTo({ top: 0, behavior: 'auto' });
        }
    } catch (err) {
        if (err && err.name === 'AbortError') return;
        window.location.href = target.href;
    } finally {
        setTopProgress('done');
    }
}

window.admNavigate = admNavigate;

function initSmoothAdminNavigation() {
    document.addEventListener('click', function (e) {
        if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
        const link = e.target.closest('a[href]');
        if (!link) return;
        if (link.hasAttribute('download') || link.target === '_blank' || link.dataset.noPjax === 'true') return;

        // Do not hijack JSF commandLink (mojarra.jsfcljs / confirmAction)
        const onclickAttr = link.getAttribute('onclick') || '';
        if (onclickAttr.includes('jsfcljs') || onclickAttr.includes('mojarra') || onclickAttr.includes('faces.util') || onclickAttr.includes('confirmAction')) {
            return;
        }

        const rawHref = link.getAttribute('href');
        if (!rawHref || rawHref === '#' || rawHref.startsWith('javascript:')) return;

        let dest;
        try {
            dest = new URL(link.href, window.location.origin);
        } catch (ex) {
            return;
        }
        if (dest.origin !== window.location.origin) return;
        if (!dest.pathname.includes('/faces/admin/')) return;

        e.preventDefault();
        admNavigate(dest.href, true);
    });

    window.addEventListener('popstate', function () {
        if (window.location.pathname.includes('/faces/admin/')) {
            admNavigate(window.location.href, false);
        }
    });
}

/* ==========================================================================
   CHART.JS RENDERERS (Clean Blue & White Mantine Palette)
   ========================================================================== */

let revChartInstance = null;
let brandChartInstance = null;
let orderChartInstance = null;

function initDashboardCharts() {
    if (typeof Chart === 'undefined') return;

    Chart.defaults.font.family = "'Be Vietnam Pro', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
    Chart.defaults.color = '#495057';

    // 1. Doanh thu - Chi phí nhập - Lợi nhuận gộp
    const revEl = document.getElementById('revenueCostProfitChart');
    if (revEl && revEl.dataset.json) {
        try {
            const payload = JSON.parse(revEl.dataset.json);
            if (revChartInstance) revChartInstance.destroy();
            revChartInstance = new Chart(revEl.getContext('2d'), {
                type: 'bar',
                data: {
                    labels: payload.labels || [],
                    datasets: [
                        {
                            type: 'bar',
                            label: 'Revenue (M VND)',
                            data: payload.revenue || [],
                            backgroundColor: '#228BE6',
                            hoverBackgroundColor: '#1C7ED6',
                            borderRadius: 6,
                            maxBarThickness: 36
                        },
                        {
                            type: 'bar',
                            label: 'Import Cost (M VND)',
                            data: payload.cost || [],
                            backgroundColor: '#A5D8FF',
                            hoverBackgroundColor: '#74C0FC',
                            borderRadius: 6,
                            maxBarThickness: 36
                        },
                        {
                            type: 'line',
                            label: 'Gross Profit (M VND)',
                            data: payload.profit || [],
                            borderColor: '#1864AB',
                            backgroundColor: 'rgba(24, 100, 171, 0.08)',
                            borderWidth: 2.5,
                            pointRadius: 4.5,
                            pointBackgroundColor: '#FFFFFF',
                            pointBorderColor: '#1864AB',
                            pointBorderWidth: 2.5,
                            tension: 0.25,
                            fill: false
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    interaction: { mode: 'index', intersect: false },
                    plugins: {
                        legend: {
                            position: 'top',
                            align: 'end',
                            labels: { boxWidth: 12, padding: 16, usePointStyle: true }
                        },
                        tooltip: {
                            backgroundColor: '#1E293B',
                            titleFont: { weight: '700' },
                            padding: 12,
                            cornerRadius: 8
                        }
                    },
                    scales: {
                        x: { grid: { display: false }, border: { display: false } },
                        y: {
                            beginAtZero: true,
                            border: { display: false },
                            grid: { color: '#EDF2F7' },
                            ticks: {
                                padding: 8,
                                callback: function (val) { return val + 'M'; }
                            }
                        }
                    }
                }
            });
        } catch (e) {
            console.warn('Revenue chart parse error', e);
        }
    }

    // 2. Tỷ trọng doanh thu theo hãng (Doughnut — legend rendered cleanly on right)
    const brandEl = document.getElementById('brandShareChart');
    if (brandEl && brandEl.dataset.json) {
        try {
            const payload = JSON.parse(brandEl.dataset.json);
            if (brandChartInstance) brandChartInstance.destroy();
            brandChartInstance = new Chart(brandEl.getContext('2d'), {
                type: 'doughnut',
                data: {
                    labels: payload.labels && payload.labels.length ? payload.labels : ['No data'],
                    datasets: [{
                        data: payload.data && payload.data.length ? payload.data : [1],
                        backgroundColor: ['#228BE6', '#FAB005', '#40C057', '#7950F2', '#15AABF', '#ADB5BD'],
                        borderColor: '#FFFFFF',
                        borderWidth: 2,
                        hoverOffset: 5
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '64%',
                    plugins: {
                        legend: { display: false }
                    }
                }
            });
        } catch (e) {
            console.warn('Brand chart parse error', e);
        }
    }

    // 3. Tình trạng đơn hàng toàn sàn (Doughnut)
    const orderEl = document.getElementById('orderStatusChart');
    if (orderEl && orderEl.dataset.json) {
        try {
            const payload = JSON.parse(orderEl.dataset.json);
            if (orderChartInstance) orderChartInstance.destroy();
            const vals = payload.data || [0, 0, 0];
            const sum = vals.reduce((a, b) => a + b, 0);
            orderChartInstance = new Chart(orderEl.getContext('2d'), {
                type: 'doughnut',
                data: {
                    labels: payload.labels || ['Completed', 'Processing', 'Cancelled'],
                    datasets: [{
                        data: sum > 0 ? vals : [1, 0, 0],
                        backgroundColor: sum > 0 ? ['#228BE6', '#74C0FC', '#FA5252'] : ['#E9ECEF', '#E9ECEF', '#E9ECEF'],
                        borderColor: '#FFFFFF',
                        borderWidth: 3,
                        hoverOffset: 5
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '66%',
                    plugins: {
                        legend: { position: 'bottom', labels: { boxWidth: 11, padding: 14, usePointStyle: true } }
                    }
                }
            });
        } catch (e) {
            console.warn('Order chart parse error', e);
        }
    }
}
