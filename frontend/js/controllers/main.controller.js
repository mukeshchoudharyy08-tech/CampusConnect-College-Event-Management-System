(function () {
    'use strict';

    angular.module('campusConnectApp')
        .controller('MainController', ['$rootScope', '$location', '$route', 'AuthService', 'ToastService',
            function ($rootScope, $location, $route, AuthService, ToastService) {
                var main = this;
                main.currentUser = AuthService.getUser();
                main.mobileSidebarOpen = false;
                main.toasts = $rootScope.toasts;

                $rootScope.$on('auth:changed', function (evt, user) {
                    main.currentUser = user;
                });

                main.isAuthenticated = function () {
                    return AuthService.isAuthenticated();
                };

                main.hasRole = function (role) {
                    return main.currentUser && main.currentUser.role === role;
                };

                main.getDashboardPath = function () {
                    return AuthService.getDashboardPath();
                };

                main.useSidebarLayout = function () {
                    if (!main.isAuthenticated()) return false;
                    var path = $location.path();
                    return path.indexOf('/student') === 0 ||
                        path.indexOf('/organizer') === 0 ||
                        path.indexOf('/admin') === 0 ||
                        path.indexOf('/tickets') === 0 ||
                        path.indexOf('/feedback') === 0;
                };

                main.isActive = function (prefix) {
                    return $location.path().indexOf(prefix) === 0;
                };

                main.getPageTitle = function () {
                    return ($route.current && $route.current.title) ? $route.current.title : 'Dashboard';
                };

                main.logout = function () {
                    AuthService.clearSession();
                    ToastService.show('Signed out successfully.', 'info');
                    $location.path('/login');
                };
            }
        ]);
})();
