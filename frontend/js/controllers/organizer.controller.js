(function () {
    'use strict';

    var app = angular.module('campusConnectApp');

    app.controller('OrganizerDashboardController', ['$timeout', 'ApiService', 'ToastService',
        function ($timeout, ApiService, ToastService) {
            var vm = this;
            vm.loading = true;
            vm.data = null;
            var chartInstance = null;

            vm.load = function () {
                vm.loading = true;
                ApiService.getOrganizerDashboard()
                    .then(function (res) {
                        vm.data = res;
                        $timeout(renderChart, 50);
                    })
                    .finally(function () {
                        vm.loading = false;
                    });
            };

            vm.markStatus = function (eventId, status) {
                ApiService.updateEventStatus(eventId, status)
                    .then(function () {
                        ToastService.show('Event status updated to ' + status, 'success');
                        vm.load();
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Status update failed.', 'danger');
                    });
            };

            vm.deleteEvent = function (ev) {
                if (!window.confirm('Delete event "' + ev.title + '"? This removes all registrations and attendance records.')) return;
                ApiService.deleteEvent(ev.id)
                    .then(function () {
                        ToastService.show('Event deleted.', 'info');
                        vm.load();
                    })
                    .catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Delete failed.', 'danger');
                    });
            };

            function renderChart() {
                var canvas = document.getElementById('organizerEventChart');
                if (!canvas || !vm.data || !vm.data.eventWiseAnalytics.length) return;
                if (chartInstance) chartInstance.destroy();

                var slice = vm.data.eventWiseAnalytics.slice(0, 8);
                chartInstance = new Chart(canvas.getContext('2d'), {
                    type: 'bar',
                    data: {
                        labels: slice.map(function (e) { return e.title.length > 22 ? e.title.substring(0, 22) + '...' : e.title; }),
                        datasets: [
                            {
                                label: 'Registrations',
                                data: slice.map(function (e) { return e.registrations; }),
                                backgroundColor: '#4D0E12',
                                borderRadius: 6
                            },
                            {
                                label: 'Attendees (PRESENT)',
                                data: slice.map(function (e) { return e.attendees; }),
                                backgroundColor: '#A5BCD6',
                                borderRadius: 6
                            }
                        ]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        plugins: { legend: { position: 'bottom' } },
                        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
                    }
                });
            }

            vm.load();
        }
    ]);

    app.controller('EventFormController', ['$routeParams', '$location', '$q', 'ApiService', 'AuthService', 'ToastService',
        function ($routeParams, $location, $q, ApiService, AuthService, ToastService) {
            var vm = this;
            vm.isEdit = !!$routeParams.id;
            vm.loading = true;
            vm.saving = false;
            vm.categories = [];
            vm.errorMessage = '';

            vm.form = {
                title: '',
                description: '',
                bannerUrl: '',
                categoryId: '',
                eventDate: null,
                startTime: null,
                endTime: null,
                venue: '',
                maxCapacity: 100,
                registrationDeadline: null,
                status: 'PUBLISHED'
            };

            function pad(n) { return n < 10 ? '0' + n : '' + n; }
            function parseDateOnly(str) {
                if (!str) return null;
                var p = str.substring(0, 10).split('-');
                return new Date(parseInt(p[0], 10), parseInt(p[1], 10) - 1, parseInt(p[2], 10));
            }
            function parseTimeOnly(str) {
                if (!str) return null;
                var p = str.split(':');
                return new Date(1970, 0, 1, parseInt(p[0], 10), parseInt(p[1], 10), 0, 0);
            }
            function parseDateTimeLocal(str) {
                if (!str) return null;
                var parts = str.split('T');
                var d = parts[0].split('-');
                var t = (parts[1] || '23:59:00').split(':');
                return new Date(parseInt(d[0], 10), parseInt(d[1], 10) - 1, parseInt(d[2], 10),
                    parseInt(t[0], 10), parseInt(t[1], 10), 0, 0);
            }
            function formatDateOnly(d) {
                return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
            }
            function formatTimeOnly(d) {
                return pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':00';
            }
            function formatDateTimeLocal(d) {
                return formatDateOnly(d) + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':00';
            }

            var tasks = [ApiService.getCategories()];
            if (vm.isEdit) {
                tasks.push(ApiService.getEvent($routeParams.id));
            }

            $q.all(tasks).then(function (results) {
                vm.categories = results[0];
                if (vm.isEdit) {
                    var ev = results[1];
                    vm.form = {
                        title: ev.title,
                        description: ev.description,
                        bannerUrl: ev.bannerUrl,
                        categoryId: ev.categoryId,
                        eventDate: parseDateOnly(ev.eventDate),
                        startTime: parseTimeOnly(ev.startTime),
                        endTime: parseTimeOnly(ev.endTime),
                        venue: ev.venue,
                        maxCapacity: ev.maxCapacity,
                        registrationDeadline: parseDateTimeLocal(ev.registrationDeadline),
                        status: ev.status
                    };
                } else {
                    if (vm.categories.length) vm.form.categoryId = vm.categories[0].id;
                    var d = new Date();
                    d.setDate(d.getDate() + 7);
                    d.setHours(0, 0, 0, 0);
                    vm.form.eventDate = new Date(d.getTime());
                    vm.form.startTime = new Date(1970, 0, 1, 10, 0, 0, 0);
                    vm.form.endTime = new Date(1970, 0, 1, 13, 0, 0, 0);
                    var dl = new Date(d.getTime());
                    dl.setDate(dl.getDate() - 1);
                    dl.setHours(23, 59, 0, 0);
                    vm.form.registrationDeadline = dl;
                }
            }).finally(function () {
                vm.loading = false;
            });

            vm.save = function (ngForm) {
                vm.errorMessage = '';
                if (ngForm && ngForm.$invalid) {
                    vm.errorMessage = 'Please complete all required fields.';
                    return;
                }
                vm.saving = true;
                var payload = {
                    title: vm.form.title,
                    description: vm.form.description,
                    bannerUrl: vm.form.bannerUrl,
                    categoryId: parseInt(vm.form.categoryId, 10),
                    eventDate: formatDateOnly(vm.form.eventDate),
                    startTime: formatTimeOnly(vm.form.startTime),
                    endTime: formatTimeOnly(vm.form.endTime),
                    venue: vm.form.venue,
                    maxCapacity: parseInt(vm.form.maxCapacity, 10),
                    registrationDeadline: formatDateTimeLocal(vm.form.registrationDeadline),
                    status: vm.form.status
                };

                var req = vm.isEdit
                    ? ApiService.updateEvent($routeParams.id, payload)
                    : ApiService.createEvent(payload);

                req.then(function (saved) {
                    ToastService.show(vm.isEdit ? 'Event updated successfully!' : 'Event created successfully!', 'success');
                    $location.path('/events/' + saved.id);
                }).catch(function (err) {
                    vm.errorMessage = (err.data && err.data.message) || 'Could not save event.';
                }).finally(function () {
                    vm.saving = false;
                });
            };
        }
    ]);

    app.controller('ParticipantsController', ['$routeParams', '$q', 'ApiService', 'ToastService',
        function ($routeParams, $q, ApiService, ToastService) {
            var vm = this;
            var eventId = $routeParams.id;
            vm.loading = true;
            vm.event = null;
            vm.participants = [];
            vm.search = '';
            vm.attendanceFilter = 'ALL';

            vm.loadParticipants = function () {
                var params = {};
                if (vm.search) params.search = vm.search;
                if (vm.attendanceFilter !== 'ALL') params.attendance = vm.attendanceFilter;

                ApiService.getParticipants(eventId, params).then(function (data) {
                    vm.participants = data;
                });
            };

            $q.all([
                ApiService.getEvent(eventId),
                ApiService.getParticipants(eventId, {})
            ]).then(function (res) {
                vm.event = res[0];
                vm.participants = res[1];
            }).finally(function () {
                vm.loading = false;
            });

            vm.downloadCsv = function () {
                ApiService.downloadParticipantsCsv(eventId).then(function (res) {
                    var url = window.URL.createObjectURL(res.data);
                    var a = document.createElement('a');
                    a.href = url;
                    a.download = 'participants-event-' + eventId + '.csv';
                    document.body.appendChild(a);
                    a.click();
                    document.body.removeChild(a);
                    window.URL.revokeObjectURL(url);
                    ToastService.show('Participant list CSV downloaded!', 'success');
                }).catch(function () {
                    ToastService.show('Failed to export participant list.', 'danger');
                });
            };
        }
    ]);
})();
