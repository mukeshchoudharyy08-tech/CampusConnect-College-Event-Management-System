(function () {
    'use strict';

    var app = angular.module('campusConnectApp');

    app.service('ToastService', ['$rootScope', '$timeout', function ($rootScope, $timeout) {
        $rootScope.toasts = $rootScope.toasts || [];
        this.show = function (message, type) {
            var toast = { message: message, type: type || 'info', id: Date.now() + Math.random() };
            $rootScope.toasts.push(toast);
            $timeout(function () {
                var idx = $rootScope.toasts.indexOf(toast);
                if (idx !== -1) $rootScope.toasts.splice(idx, 1);
            }, 4000);
        };
    }]);

    app.service('AuthService', ['$http', '$rootScope', 'API_BASE', function ($http, $rootScope, API_BASE) {
        var self = this;

        this.getToken = function () {
            return localStorage.getItem('cc_token');
        };

        this.getUser = function () {
            try {
                var raw = localStorage.getItem('cc_user');
                return raw ? JSON.parse(raw) : null;
            } catch (e) {
                return null;
            }
        };

        this.setSession = function (token, user) {
            if (token) localStorage.setItem('cc_token', token);
            if (user) localStorage.setItem('cc_user', JSON.stringify(user));
            $rootScope.$broadcast('auth:changed', user);
        };

        this.clearSession = function () {
            localStorage.removeItem('cc_token');
            localStorage.removeItem('cc_user');
            $rootScope.$broadcast('auth:changed', null);
        };

        this.isAuthenticated = function () {
            return !!self.getToken() && !!self.getUser();
        };

        this.getDashboardPath = function () {
            var u = self.getUser();
            if (!u) return '/events';
            if (u.role === 'ADMIN') return '/admin/dashboard';
            if (u.role === 'ORGANIZER') return '/organizer/dashboard';
            return '/student/dashboard';
        };

        this.login = function (credentials) {
            return $http.post(API_BASE + '/auth/login', credentials).then(function (res) {
                if (res.data.token) {
                    self.setSession(res.data.token, res.data.user);
                }
                return res.data;
            });
        };

        this.register = function (payload) {
            return $http.post(API_BASE + '/auth/register', payload).then(function (res) {
                if (res.data.token) {
                    self.setSession(res.data.token, res.data.user);
                }
                return res.data;
            });
        };
    }]);

    app.service('ApiService', ['$http', 'API_BASE', function ($http, API_BASE) {
        this.getPublicStats = function () {
            return $http.get(API_BASE + '/public/stats').then(function (r) { return r.data; });
        };

        // Categories
        this.getCategories = function () {
            return $http.get(API_BASE + '/categories').then(function (r) { return r.data; });
        };
        this.createCategory = function (data) {
            return $http.post(API_BASE + '/categories', data).then(function (r) { return r.data; });
        };
        this.updateCategory = function (id, data) {
            return $http.put(API_BASE + '/categories/' + id, data).then(function (r) { return r.data; });
        };
        this.deleteCategory = function (id) {
            return $http.delete(API_BASE + '/categories/' + id).then(function (r) { return r.data; });
        };

        // Events
        this.getEvents = function (params) {
            return $http.get(API_BASE + '/events', { params: params || {} }).then(function (r) { return r.data; });
        };
        this.getEvent = function (id) {
            return $http.get(API_BASE + '/events/' + id).then(function (r) { return r.data; });
        };
        this.createEvent = function (data) {
            return $http.post(API_BASE + '/events', data).then(function (r) { return r.data; });
        };
        this.updateEvent = function (id, data) {
            return $http.put(API_BASE + '/events/' + id, data).then(function (r) { return r.data; });
        };
        this.updateEventStatus = function (id, status) {
            return $http.patch(API_BASE + '/events/' + id + '/status', { status: status }).then(function (r) { return r.data; });
        };
        this.deleteEvent = function (id) {
            return $http.delete(API_BASE + '/events/' + id).then(function (r) { return r.data; });
        };
        this.getParticipants = function (eventId, params) {
            return $http.get(API_BASE + '/events/' + eventId + '/participants', { params: params || {} }).then(function (r) { return r.data; });
        };
        this.downloadParticipantsCsv = function (eventId) {
            return $http.get(API_BASE + '/events/' + eventId + '/participants/export', { responseType: 'blob' });
        };

        // Registrations & QR
        this.registerForEvent = function (eventId) {
            return $http.post(API_BASE + '/registrations', { eventId: eventId }).then(function (r) { return r.data; });
        };
        this.getMyRegistrations = function () {
            return $http.get(API_BASE + '/registrations/my').then(function (r) { return r.data; });
        };
        this.getTicket = function (regId) {
            return $http.get(API_BASE + '/registrations/' + regId).then(function (r) { return r.data; });
        };
        this.downloadQrPng = function (regId) {
            return $http.get(API_BASE + '/registrations/' + regId + '/qr', { responseType: 'blob' });
        };
        this.cancelRegistration = function (regId) {
            return $http.delete(API_BASE + '/registrations/' + regId).then(function (r) { return r.data; });
        };

        // Attendance
        this.scanQr = function (payload) {
            return $http.post(API_BASE + '/attendance/scan', payload).then(function (r) { return r.data; });
        };
        this.getEventAttendance = function (eventId) {
            return $http.get(API_BASE + '/attendance/event/' + eventId).then(function (r) { return r.data; });
        };

        // Feedback
        this.submitFeedback = function (data) {
            return $http.post(API_BASE + '/feedback', data).then(function (r) { return r.data; });
        };
        this.getEventFeedback = function (eventId) {
            return $http.get(API_BASE + '/feedback/event/' + eventId).then(function (r) { return r.data; });
        };
        this.getMyFeedback = function () {
            return $http.get(API_BASE + '/feedback/my').then(function (r) { return r.data; });
        };
        this.getOrganizerFeedback = function () {
            return $http.get(API_BASE + '/feedback/organizer').then(function (r) { return r.data; });
        };

        // Dashboards & Admin
        this.getStudentDashboard = function () {
            return $http.get(API_BASE + '/dashboard/student').then(function (r) { return r.data; });
        };
        this.getOrganizerDashboard = function () {
            return $http.get(API_BASE + '/dashboard/organizer').then(function (r) { return r.data; });
        };
        this.getAdminDashboard = function () {
            return $http.get(API_BASE + '/dashboard/admin').then(function (r) { return r.data; });
        };
        this.getUsers = function (params) {
            return $http.get(API_BASE + '/admin/users', { params: params || {} }).then(function (r) { return r.data; });
        };
        this.updateUserStatus = function (id, status) {
            return $http.patch(API_BASE + '/admin/users/' + id + '/status', { status: status }).then(function (r) { return r.data; });
        };
    }]);
})();
