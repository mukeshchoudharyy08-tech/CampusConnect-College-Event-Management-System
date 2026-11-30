(function () {
    'use strict';

    angular.module('campusConnectApp')
        .controller('AuthController', ['$location', 'AuthService', 'ToastService',
            function ($location, AuthService, ToastService) {
                var vm = this;

                if (AuthService.isAuthenticated()) {
                    $location.path(AuthService.getDashboardPath());
                    return;
                }

                vm.loginForm = { email: '', password: '' };
                vm.regForm = {
                    fullName: '',
                    email: '',
                    password: '',
                    confirmPassword: '',
                    role: 'STUDENT',
                    studentId: '',
                    department: 'Computer Science',
                    phone: '',
                    organizationName: ''
                };
                vm.loading = false;
                vm.errorMessage = '';
                vm.pendingNotice = '';

                vm.fillDemo = function (role) {
                    vm.errorMessage = '';
                    if (role === 'STUDENT') {
                        vm.loginForm = { email: 'student@campusconnect.edu', password: 'Student@123' };
                    } else if (role === 'ORGANIZER') {
                        vm.loginForm = { email: 'organizer@campusconnect.edu', password: 'Organizer@123' };
                    } else if (role === 'ADMIN') {
                        vm.loginForm = { email: 'admin@campusconnect.edu', password: 'Admin@123' };
                    }
                };

                vm.login = function (form) {
                    if (form && form.$invalid) {
                        vm.errorMessage = 'Please enter a valid email and password.';
                        return;
                    }
                    vm.loading = true;
                    vm.errorMessage = '';
                    AuthService.login(vm.loginForm)
                        .then(function (res) {
                            ToastService.show('Welcome back, ' + res.user.fullName + '!', 'success');
                            $location.path(AuthService.getDashboardPath());
                        })
                        .catch(function (err) {
                            vm.errorMessage = (err.data && err.data.message) || 'Login failed. Check your credentials.';
                        })
                        .finally(function () {
                            vm.loading = false;
                        });
                };

                vm.register = function (form) {
                    vm.errorMessage = '';
                    vm.pendingNotice = '';
                    if (form && form.$invalid) {
                        vm.errorMessage = 'Please fill in all required fields correctly.';
                        return;
                    }
                    if (vm.regForm.password !== vm.regForm.confirmPassword) {
                        vm.errorMessage = 'Passwords do not match.';
                        return;
                    }
                    vm.loading = true;
                    var payload = angular.copy(vm.regForm);
                    delete payload.confirmPassword;

                    AuthService.register(payload)
                        .then(function (res) {
                            if (res.token) {
                                ToastService.show('Account created! Welcome to CampusConnect.', 'success');
                                $location.path(AuthService.getDashboardPath());
                            } else {
                                vm.pendingNotice = res.message;
                                ToastService.show('Registration submitted for admin approval.', 'info');
                            }
                        })
                        .catch(function (err) {
                            vm.errorMessage = (err.data && err.data.message) || 'Registration failed.';
                        })
                        .finally(function () {
                            vm.loading = false;
                        });
                };
            }
        ]);
})();
