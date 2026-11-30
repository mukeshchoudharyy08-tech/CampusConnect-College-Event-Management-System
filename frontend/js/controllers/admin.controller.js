(function () {
    'use strict';

    var app = angular.module('campusConnectApp');

    app.controller('AdminDashboardController', ['$timeout', 'ApiService',
        function ($timeout, ApiService) {
            var vm = this;
            vm.loading = true;
            vm.data = null;
            var monthlyChart = null;
            var categoryChart = null;

            ApiService.getAdminDashboard()
                .then(function (res) {
                    vm.data = res;
                    $timeout(renderCharts, 50);
                })
                .finally(function () {
                    vm.loading = false;
                });

            function renderCharts() {
                if (!vm.data) return;

                var mCanvas = document.getElementById('adminMonthlyChart');
                if (mCanvas && vm.data.monthlyRegistrations) {
                    if (monthlyChart) monthlyChart.destroy();
                    monthlyChart = new Chart(mCanvas.getContext('2d'), {
                        type: 'line',
                        data: {
                            labels: vm.data.monthlyRegistrations.labels,
                            datasets: [{
                                label: 'Monthly Registrations',
                                data: vm.data.monthlyRegistrations.values,
                                borderColor: '#4D0E12',
                                backgroundColor: 'rgba(165, 188, 214, 0.35)',
                                tension: 0.35,
                                fill: true,
                                pointRadius: 5,
                                pointBackgroundColor: '#F5EFC6',
                                pointBorderColor: '#231815'
                            }]
                        },
                        options: {
                            responsive: true,
                            maintainAspectRatio: false,
                            plugins: { legend: { display: false } },
                            scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
                        }
                    });
                }

                var cCanvas = document.getElementById('adminCategoryChart');
                if (cCanvas && vm.data.categoryDistribution) {
                    if (categoryChart) categoryChart.destroy();
                    categoryChart = new Chart(cCanvas.getContext('2d'), {
                        type: 'doughnut',
                        data: {
                            labels: vm.data.categoryDistribution.labels,
                            datasets: [{
                                data: vm.data.categoryDistribution.values,
                                backgroundColor: ['#4D0E12', '#A5BCD6', '#4A2E27', '#F5EFC6', '#231815', '#7c2b30', '#7b97b8']
                            }]
                        },
                        options: {
                            responsive: true,
                            maintainAspectRatio: false,
                            plugins: { legend: { position: 'bottom' } }
                        }
                    });
                }
            }
        }
    ]);

    app.controller('UserManagementController', ['ApiService', 'ToastService',
        function (ApiService, ToastService) {
            var vm = this;
            vm.loading = true;
            vm.users = [];
            vm.filters = { role: '', status: '', search: '' };

            vm.load = function () {
                vm.loading = true;
                var params = {};
                if (vm.filters.role) params.role = vm.filters.role;
                if (vm.filters.status) params.status = vm.filters.status;
                if (vm.filters.search) params.search = vm.filters.search;

                ApiService.getUsers(params)
                    .then(function (data) {
                        vm.users = data;
                    })
                    .finally(function () {
                        vm.loading = false;
                    });
            };

            vm.setStatus = function (user, newStatus) {
                ApiService.updateUserStatus(user.id, newStatus)
                    .then(function (updated) {
                        user.status = updated.status;
                        ToastService.show(user.fullName + ' is now ' + newStatus, 'success');
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Status update failed.', 'danger');
                    });
            };

            vm.load();
        }
    ]);

    app.controller('CategoryManagementController', ['ApiService', 'ToastService',
        function (ApiService, ToastService) {
            var vm = this;
            vm.loading = true;
            vm.categories = [];
            vm.editingId = null;
            vm.form = { name: '', description: '', icon: 'bi-tag', color: '#4f46e5' };

            vm.load = function () {
                vm.loading = true;
                ApiService.getCategories()
                    .then(function (data) {
                        vm.categories = data;
                    })
                    .finally(function () {
                        vm.loading = false;
                    });
            };

            vm.edit = function (cat) {
                vm.editingId = cat.id;
                vm.form = { name: cat.name, description: cat.description, icon: cat.icon, color: cat.color };
            };

            vm.resetForm = function () {
                vm.editingId = null;
                vm.form = { name: '', description: '', icon: 'bi-tag', color: '#4f46e5' };
            };

            vm.save = function () {
                if (!vm.form.name) return;
                var req = vm.editingId
                    ? ApiService.updateCategory(vm.editingId, vm.form)
                    : ApiService.createCategory(vm.form);
                req.then(function () {
                    ToastService.show(vm.editingId ? 'Category updated!' : 'Category created!', 'success');
                    vm.resetForm();
                    vm.load();
                }).catch(function (err) {
                    ToastService.show((err.data && err.data.message) || 'Action failed.', 'danger');
                });
            };

            vm.remove = function (cat) {
                if (!window.confirm('Delete category "' + cat.name + '"?')) return;
                ApiService.deleteCategory(cat.id)
                    .then(function () {
                        ToastService.show('Category deleted.', 'info');
                        vm.load();
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Cannot delete category.', 'danger');
                    });
            };

            vm.load();
        }
    ]);
})();
