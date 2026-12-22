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

document.addEventListener('DOMContentLoaded', function () {
    const shell = document.getElementById('appShell');
    if (shell && window.innerWidth > 992 && localStorage.getItem('tz_sidebar_collapsed') === '1') {
        shell.classList.add('sidebar-collapsed');
    }

    // Automatically guard any broken product image thumbnails
    document.querySelectorAll('img.m-thumb').forEach(function (img) {
        img.addEventListener('error', function () { handleBrokenImg(img); });
        if (img.complete && img.naturalWidth === 0) {
            handleBrokenImg(img);
        }
    });

    initDashboardCharts();
});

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
                            label: 'Doanh thu (triệu VNĐ)',
                            data: payload.revenue || [],
                            backgroundColor: '#228BE6',
                            hoverBackgroundColor: '#1C7ED6',
                            borderRadius: 6,
                            maxBarThickness: 36
                        },
                        {
                            type: 'bar',
                            label: 'Chi phí nhập (triệu VNĐ)',
                            data: payload.cost || [],
                            backgroundColor: '#A5D8FF',
                            hoverBackgroundColor: '#74C0FC',
                            borderRadius: 6,
                            maxBarThickness: 36
                        },
                        {
                            type: 'line',
                            label: 'Lợi nhuận gộp (triệu VNĐ)',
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
                                callback: function (val) { return val + ' tr'; }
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
                    labels: payload.labels && payload.labels.length ? payload.labels : ['Chưa có dữ liệu'],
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
                    labels: payload.labels || ['Thành công', 'Đang xử lý', 'Đã hủy'],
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
