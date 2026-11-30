(function () {
    'use strict';

    var app = angular.module('campusConnectApp');

    app.controller('LandingController', ['$q', 'ApiService', 'AuthService',
        function ($q, ApiService, AuthService) {
            var vm = this;
            vm.loading = true;
            vm.stats = {};
            vm.categories = [];
            vm.upcomingEvents = [];
            vm.isAuthenticated = AuthService.isAuthenticated;
            vm.dashboardPath = AuthService.getDashboardPath;

            $q.all([
                ApiService.getPublicStats(),
                ApiService.getCategories(),
                ApiService.getEvents({ upcomingOnly: true })
            ]).then(function (results) {
                vm.stats = results[0];
                vm.categories = results[1];
                vm.upcomingEvents = results[2].slice(0, 6);
            }).finally(function () {
                vm.loading = false;
            });
        }
    ]);

    app.controller('EventListController', ['$routeParams', '$location', '$q', 'ApiService',
        function ($routeParams, $location, $q, ApiService) {
            var vm = this;
            vm.loading = true;
            vm.events = [];
            vm.categories = [];
            vm.filters = {
                search: '',
                categoryId: $routeParams.categoryId ? parseInt($routeParams.categoryId, 10) : '',
                status: 'PUBLISHED'
            };

            vm.loadEvents = function () {
                vm.loading = true;
                var params = {};
                if (vm.filters.search) params.search = vm.filters.search;
                if (vm.filters.categoryId) params.categoryId = vm.filters.categoryId;
                if (vm.filters.status && vm.filters.status !== 'ALL') params.status = vm.filters.status;

                ApiService.getEvents(params)
                    .then(function (data) {
                        vm.events = data;
                    })
                    .finally(function () {
                        vm.loading = false;
                    });
            };

            vm.selectCategory = function (catId) {
                vm.filters.categoryId = catId;
                vm.loadEvents();
            };

            vm.resetFilters = function () {
                vm.filters = { search: '', categoryId: '', status: 'PUBLISHED' };
                vm.loadEvents();
            };

            $q.all([ApiService.getCategories(), ApiService.getEvents({ status: 'PUBLISHED' })])
                .then(function (res) {
                    vm.categories = res[0];
                    if (vm.filters.categoryId) {
                        vm.loadEvents();
                    } else {
                        vm.events = res[1];
                        vm.loading = false;
                    }
                })
                .catch(function () {
                    vm.loading = false;
                });
        }
    ]);

    app.controller('EventDetailController', ['$routeParams', '$location', 'ApiService', 'AuthService', 'ToastService',
        function ($routeParams, $location, ApiService, AuthService, ToastService) {
            var vm = this;
            var eventId = $routeParams.id;
            vm.loading = true;
            vm.actionLoading = false;
            vm.event = null;
            vm.feedbackSummary = null;
            vm.errorMessage = '';
            vm.currentUser = AuthService.getUser();
            vm.isStudent = vm.currentUser && vm.currentUser.role === 'STUDENT';

            vm.loadDetails = function () {
                vm.loading = true;
                ApiService.getEvent(eventId)
                    .then(function (ev) {
                        vm.event = ev;
                        return ApiService.getEventFeedback(eventId);
                    })
                    .then(function (fb) {
                        vm.feedbackSummary = fb;
                    })
                    .catch(function (err) {
                        vm.errorMessage = (err.data && err.data.message) || 'Could not load event details.';
                    })
                    .finally(function () {
                        vm.loading = false;
                    });
            };

            vm.register = function () {
                if (!AuthService.isAuthenticated()) {
                    ToastService.show('Please sign in as a student to register.', 'warning');
                    $location.path('/login');
                    return;
                }
                vm.actionLoading = true;
                ApiService.registerForEvent(vm.event.id)
                    .then(function (reg) {
                        ToastService.show('Registration confirmed! Your QR ticket is ready.', 'success');
                        $location.path('/tickets/' + reg.id);
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Registration failed.', 'danger');
                    })
                    .finally(function () {
                        vm.actionLoading = false;
                    });
            };

            vm.cancelRegistration = function () {
                if (!vm.event.currentUserRegistrationId) return;
                vm.actionLoading = true;
                ApiService.cancelRegistration(vm.event.currentUserRegistrationId)
                    .then(function () {
                        ToastService.show('Registration cancelled.', 'info');
                        vm.loadDetails();
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Could not cancel registration.', 'danger');
                    })
                    .finally(function () {
                        vm.actionLoading = false;
                    });
            };

            vm.seatPercentage = function () {
                if (!vm.event || !vm.event.maxCapacity) return 0;
                return Math.min(100, Math.round((vm.event.currentRegistrations / vm.event.maxCapacity) * 100));
            };

            vm.deleteEvent = function () {
                if (!window.confirm('Delete event "' + vm.event.title + '"? This action cannot be undone.')) return;
                vm.actionLoading = true;
                ApiService.deleteEvent(vm.event.id)
                    .then(function () {
                        ToastService.show('Event deleted.', 'info');
                        $location.path('/events');
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Delete failed.', 'danger');
                    })
                    .finally(function () {
                        vm.actionLoading = false;
                    });
            };

            vm.loadDetails();
        }
    ]);
})();
