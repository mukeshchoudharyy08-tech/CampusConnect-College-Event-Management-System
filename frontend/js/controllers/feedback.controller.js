(function () {
    'use strict';

    angular.module('campusConnectApp')
        .controller('FeedbackController', ['$q', 'ApiService', 'AuthService', 'ToastService',
            function ($q, ApiService, AuthService, ToastService) {
                var vm = this;
                vm.user = AuthService.getUser();
                vm.isStudent = vm.user && vm.user.role === 'STUDENT';
                vm.loading = true;
                vm.pendingEvents = [];
                vm.myFeedback = [];
                vm.organizerFeedback = [];
                vm.events = [];
                vm.selectedEventSummary = null;
                vm.selectedEventId = '';

                vm.form = { eventId: '', rating: 5, comment: '' };
                vm.submitting = false;

                vm.loadStudentFeedback = function () {
                    vm.loading = true;
                    $q.all([
                        ApiService.getStudentDashboard(),
                        ApiService.getMyFeedback()
                    ]).then(function (res) {
                        vm.pendingEvents = res[0].pendingFeedbackEvents || [];
                        vm.myFeedback = res[1] || [];
                        if (vm.pendingEvents.length) {
                            vm.form.eventId = vm.pendingEvents[0].eventId;
                        }
                    }).finally(function () {
                        vm.loading = false;
                    });
                };

                vm.loadOrganizerOrAdminFeedback = function () {
                    vm.loading = true;
                    var eventParams = vm.user.role === 'ORGANIZER' ? { organizerId: vm.user.id } : {};
                    $q.all([
                        ApiService.getEvents(eventParams),
                        ApiService.getOrganizerFeedback()
                    ]).then(function (res) {
                        vm.events = res[0];
                        vm.organizerFeedback = res[1];
                        if (vm.events.length) {
                            vm.selectedEventId = vm.events[0].id;
                            vm.loadEventSummary();
                        }
                    }).finally(function () {
                        vm.loading = false;
                    });
                };

                vm.loadEventSummary = function () {
                    if (!vm.selectedEventId) {
                        vm.selectedEventSummary = null;
                        return;
                    }
                    ApiService.getEventFeedback(vm.selectedEventId).then(function (summary) {
                        vm.selectedEventSummary = summary;
                    });
                };

                vm.setRating = function (stars) {
                    vm.form.rating = stars;
                };

                vm.submitFeedback = function () {
                    if (!vm.form.eventId) return;
                    vm.submitting = true;
                    ApiService.submitFeedback({
                        eventId: parseInt(vm.form.eventId, 10),
                        rating: vm.form.rating,
                        comment: vm.form.comment
                    }).then(function () {
                        ToastService.show('Thank you for your feedback!', 'success');
                        vm.form.comment = '';
                        vm.form.rating = 5;
                        vm.loadStudentFeedback();
                    }).catch(function (err) {
                        ToastService.show((err.data && err.data.message) || 'Failed to submit feedback.', 'danger');
                    }).finally(function () {
                        vm.submitting = false;
                    });
                };

                if (vm.isStudent) {
                    vm.loadStudentFeedback();
                } else {
                    vm.loadOrganizerOrAdminFeedback();
                }
            }
        ]);
})();
