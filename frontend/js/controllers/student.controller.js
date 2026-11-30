(function () {
    'use strict';

    var app = angular.module('campusConnectApp');

    app.controller('StudentDashboardController', ['ApiService',
        function (ApiService) {
            var vm = this;
            vm.loading = true;
            vm.data = null;
            vm.errorMessage = '';

            ApiService.getStudentDashboard()
                .then(function (res) {
                    vm.data = res;
                })
                .catch(function (err) {
                    vm.errorMessage = (err.data && err.data.message) || 'Failed to load student dashboard.';
                })
                .finally(function () {
                    vm.loading = false;
                });
        }
    ]);

    app.controller('MyRegistrationsController', ['ApiService', 'ToastService',
        function (ApiService, ToastService) {
            var vm = this;
            vm.loading = true;
            vm.registrations = [];
            vm.activeTab = 'ALL';

            vm.load = function () {
                vm.loading = true;
                ApiService.getMyRegistrations()
                    .then(function (data) {
                        vm.registrations = data;
                    })
                    .finally(function () {
                        vm.loading = false;
                    });
            };

            vm.filteredRegistrations = function () {
                return vm.registrations.filter(function (r) {
                    if (vm.activeTab === 'UPCOMING') {
                        return r.status === 'CONFIRMED' && r.eventStatus === 'PUBLISHED';
                    }
                    if (vm.activeTab === 'ATTENDED') {
                        return r.attended;
                    }
                    if (vm.activeTab === 'CANCELLED') {
                        return r.status === 'CANCELLED';
                    }
                    return true;
                });
            };

            vm.cancel = function (reg) {
                if (!window.confirm('Cancel registration for "' + reg.eventTitle + '"?')) return;
                ApiService.cancelRegistration(reg.id)
                    .then(function () {
                        ToastService.show('Registration cancelled.', 'info');
                        vm.load();
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Cancellation failed.', 'danger');
                    });
            };

            vm.load();
        }
    ]);

    app.controller('QrTicketController', ['$routeParams', 'ApiService', 'ToastService',
        function ($routeParams, ApiService, ToastService) {
            var vm = this;
            vm.loading = true;
            vm.ticket = null;
            vm.errorMessage = '';

            ApiService.getTicket($routeParams.id)
                .then(function (data) {
                    vm.ticket = data;
                })
                .catch(function (err) {
                    vm.errorMessage = (err.data && err.data.message) || 'Could not load QR ticket.';
                })
                .finally(function () {
                    vm.loading = false;
                });

            vm.downloadQr = function () {
                if (!vm.ticket) return;
                ApiService.downloadQrPng(vm.ticket.id)
                    .then(function (res) {
                        var url = window.URL.createObjectURL(res.data);
                        var a = document.createElement('a');
                        a.href = url;
                        a.download = 'CampusConnect-' + vm.ticket.registrationCode + '.png';
                        document.body.appendChild(a);
                        a.click();
                        document.body.removeChild(a);
                        window.URL.revokeObjectURL(url);
                        ToastService.show('QR ticket downloaded!', 'success');
                    })
                    .catch(function () {
                        ToastService.show('Failed to download QR PNG.', 'danger');
                    });
            };

            vm.printTicket = function () {
                window.print();
            };
        }
    ]);
})();
