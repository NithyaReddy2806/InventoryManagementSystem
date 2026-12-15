/* ==========================================================================
   Dashboard Charts (Chart.js) backed by live MySQL aggregates
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    const dataHolder = document.getElementById('dashboardChartData');
    if (!dataHolder || typeof Chart === 'undefined') {
        return;
    }

    const labels = JSON.parse(dataHolder.getAttribute('data-labels') || '[]');
    const quantities = JSON.parse(dataHolder.getAttribute('data-quantities') || '[]');
    const stockInTotal = Number(dataHolder.getAttribute('data-stock-in') || '0');
    const stockOutTotal = Number(dataHolder.getAttribute('data-stock-out') || '0');

    const categoryCanvas = document.getElementById('categoryStockChart');
    if (categoryCanvas) {
        new Chart(categoryCanvas, {
            type: 'doughnut',
            data: {
                labels: labels.length > 0 ? labels : ['No Products Yet'],
                datasets: [{
                    data: quantities.length > 0 ? quantities : [1],
                    backgroundColor: [
                        '#2563eb',
                        '#0f766e',
                        '#f59e0b',
                        '#6366f1',
                        '#ec4899',
                        '#14b8a6',
                        '#8b5cf6'
                    ],
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { boxWidth: 12, padding: 14 }
                    }
                }
            }
        });
    }

    const movementCanvas = document.getElementById('stockMovementChart');
    if (movementCanvas) {
        new Chart(movementCanvas, {
            type: 'bar',
            data: {
                labels: ['Stock IN (Units)', 'Stock OUT (Units)'],
                datasets: [{
                    label: 'Total Units Moved',
                    data: [stockInTotal, stockOutTotal],
                    backgroundColor: ['#16a34a', '#dc2626'],
                    borderRadius: 8,
                    maxBarThickness: 64
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: { precision: 0 }
                    }
                }
            }
        });
    }
});
