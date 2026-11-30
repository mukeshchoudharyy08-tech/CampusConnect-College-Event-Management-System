(function () {
    'use strict';

    var app = angular.module('campusConnectApp', ['ngRoute']);

    var isLocalHost = (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1');
    var defaultApiBase = window.__CC_API_BASE__ || (isLocalHost ? 'http://localhost:8080/api' : '/api');
    app.constant('API_BASE', defaultApiBase);

    app.config(['$routeProvider', '$httpProvider', function ($routeProvider, $httpProvider) {
        $httpProvider.interceptors.push('AuthInterceptor');

        $routeProvider
            .when('/', {
                templateUrl: 'views/landing.html',
                controller: 'LandingController',
                controllerAs: 'vm',
                title: 'Welcome'
            })
            .when('/login', {
                templateUrl: 'views/login.html',
                controller: 'AuthController',
                controllerAs: 'vm',
                title: 'Sign In'
            })
            .when('/register', {
                templateUrl: 'views/register.html',
                controller: 'AuthController',
                controllerAs: 'vm',
                title: 'Create Account'
            })
            .when('/events', {
                templateUrl: 'views/events.html',
                controller: 'EventListController',
                controllerAs: 'vm',
                title: 'Explore Events'
            })
            .when('/events/:id', {
                templateUrl: 'views/event-details.html',
                controller: 'EventDetailController',
                controllerAs: 'vm',
                title: 'Event Details'
            })
            .when('/student/dashboard', {
                templateUrl: 'views/student-dashboard.html',
                controller: 'StudentDashboardController',
                controllerAs: 'vm',
                title: 'Student Dashboard',
                roles: ['STUDENT']
            })
            .when('/student/registrations', {
                templateUrl: 'views/my-registrations.html',
                controller: 'MyRegistrationsController',
                controllerAs: 'vm',
                title: 'My Registrations',
                roles: ['STUDENT']
            })
            .when('/tickets/:id', {
                templateUrl: 'views/qr-ticket.html',
                controller: 'QrTicketController',
                controllerAs: 'vm',
                title: 'Digital QR Ticket',
                roles: ['STUDENT', 'ORGANIZER', 'ADMIN']
            })
            .when('/organizer/dashboard', {
                templateUrl: 'views/organizer-dashboard.html',
                controller: 'OrganizerDashboardController',
                controllerAs: 'vm',
                title: 'Organizer Dashboard',
                roles: ['ORGANIZER', 'ADMIN']
            })
            .when('/organizer/events/new', {
                templateUrl: 'views/event-form.html',
                controller: 'EventFormController',
                controllerAs: 'vm',
                title: 'Create Event',
                roles: ['ORGANIZER', 'ADMIN']
            })
            .when('/organizer/events/:id/edit', {
                templateUrl: 'views/event-form.html',
                controller: 'EventFormController',
                controllerAs: 'vm',
                title: 'Edit Event',
                roles: ['ORGANIZER', 'ADMIN']
            })
            .when('/organizer/events/:id/participants', {
                templateUrl: 'views/participants.html',
                controller: 'ParticipantsController',
                controllerAs: 'vm',
                title: 'Participant Management',
                roles: ['ORGANIZER', 'ADMIN']
            })
            .when('/organizer/scanner', {
                templateUrl: 'views/qr-scanner.html',
                controller: 'QrScannerController',
                controllerAs: 'vm',
                title: 'QR Attendance Scanner',
                roles: ['ORGANIZER', 'ADMIN']
            })
            .when('/feedback', {
                templateUrl: 'views/feedback.html',
                controller: 'FeedbackController',
                controllerAs: 'vm',
                title: 'Feedback & Ratings',
                roles: ['STUDENT', 'ORGANIZER', 'ADMIN']
            })
            .when('/admin/dashboard', {
                templateUrl: 'views/admin-dashboard.html',
                controller: 'AdminDashboardController',
                controllerAs: 'vm',
                title: 'Admin Dashboard',
                roles: ['ADMIN']
            })
            .when('/admin/users', {
                templateUrl: 'views/admin-users.html',
                controller: 'UserManagementController',
                controllerAs: 'vm',
                title: 'User Management',
                roles: ['ADMIN']
            })
            .when('/admin/categories', {
                templateUrl: 'views/admin-categories.html',
                controller: 'CategoryManagementController',
                controllerAs: 'vm',
                title: 'Category Management',
                roles: ['ADMIN']
            })
            .otherwise({
                redirectTo: '/'
            });
    }]);

    app.factory('AuthInterceptor', ['$q', '$location', '$injector', 'API_BASE', function ($q, $location, $injector, API_BASE) {
        return {
            request: function (config) {
                var token = localStorage.getItem('cc_token');
                if (token && config.url.indexOf(API_BASE) === 0) {
                    config.headers.Authorization = 'Bearer ' + token;
                }
                return config;
            },
            responseError: function (rejection) {
                if (rejection.status === 401 && $location.path() !== '/login') {
                    var AuthService = $injector.get('AuthService');
                    AuthService.clearSession();
                    $location.path('/login');
                }
                return $q.reject(rejection);
            }
        };
    }]);

    app.run(['$rootScope', '$location', 'AuthService', 'ToastService', function ($rootScope, $location, AuthService, ToastService) {
        $rootScope.$on('$routeChangeStart', function (event, next) {
            if (!next || !next.roles) return;
            if (!AuthService.isAuthenticated()) {
                event.preventDefault();
                ToastService.show('Please sign in to access that page.', 'warning');
                $location.path('/login');
                return;
            }
            var user = AuthService.getUser();
            if (!user || next.roles.indexOf(user.role) === -1) {
                event.preventDefault();
                ToastService.show('Access denied for your role.', 'danger');
                $location.path(AuthService.getDashboardPath());
            }
        });
    }]);
})();
