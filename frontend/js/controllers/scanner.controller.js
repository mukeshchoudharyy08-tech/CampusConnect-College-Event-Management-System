(function () {
    'use strict';

    angular.module('campusConnectApp')
        .controller('QrScannerController', ['$scope', '$timeout', 'ApiService', 'AuthService', 'ToastService',
            function ($scope, $timeout, ApiService, AuthService, ToastService) {
                var vm = this;
                var user = AuthService.getUser();
                var html5QrCode = null;
                var lastDecoded = '';
                var lastScanTime = 0;

                vm.events = [];
                vm.selectedEventId = '';
                vm.manualCode = '';
                vm.cameraRunning = false;
                vm.scanning = false;
                vm.scanResult = null;
                vm.attendanceList = [];

                var params = (user && user.role === 'ORGANIZER') ? { organizerId: user.id } : {};
                ApiService.getEvents(params).then(function (data) {
                    vm.events = data.filter(function (e) { return e.status !== 'CANCELLED'; });
                    if (vm.events.length) {
                        vm.selectedEventId = vm.events[0].id;
                        vm.loadAttendance();
                    }
                });

                vm.loadAttendance = function () {
                    if (!vm.selectedEventId) {
                        vm.attendanceList = [];
                        return;
                    }
                    ApiService.getEventAttendance(vm.selectedEventId).then(function (data) {
                        vm.attendanceList = data;
                    });
                };

                vm.processPayload = function (qrPayload) {
                    if (!qrPayload || vm.scanning) return;
                    vm.scanning = true;
                    ApiService.scanQr({
                        qrPayload: qrPayload.trim(),
                        expectedEventId: vm.selectedEventId ? parseInt(vm.selectedEventId, 10) : null
                    }).then(function (res) {
                        vm.scanResult = res;
                        if (res.result === 'PRESENT') {
                            ToastService.show('Checked in: ' + res.studentName, 'success');
                            vm.loadAttendance();
                        } else if (res.result === 'DUPLICATE_ENTRY') {
                            ToastService.show('Duplicate entry detected for ' + res.studentName, 'warning');
                        } else {
                            ToastService.show('Invalid QR Code', 'danger');
                        }
                    }).catch(function (err) {
                        vm.scanResult = {
                            result: 'INVALID_QR_CODE',
                            message: (err.data && err.data.message) || 'Verification failed'
                        };
                        ToastService.show(vm.scanResult.message, 'danger');
                    }).finally(function () {
                        vm.scanning = false;
                    });
                };

                vm.submitManual = function () {
                    if (!vm.manualCode) return;
                    vm.processPayload(vm.manualCode);
                    vm.manualCode = '';
                };

                vm.startCamera = function () {
                    if (vm.cameraRunning || typeof Html5Qrcode === 'undefined') return;
                    html5QrCode = new Html5Qrcode('qr-reader');
                    vm.cameraRunning = true;
                    html5QrCode.start(
                        { facingMode: 'environment' },
                        { fps: 10, qrbox: { width: 240, height: 240 } },
                        function (decodedText) {
                            var now = Date.now();
                            if (decodedText === lastDecoded && now - lastScanTime < 3000) return;
                            lastDecoded = decodedText;
                            lastScanTime = now;
                            $scope.$applyAsync(function () {
                                vm.processPayload(decodedText);
                            });
                        },
                        function () { /* ignore frame decode misses */ }
                    ).catch(function () {
                        $scope.$applyAsync(function () {
                            vm.cameraRunning = false;
                            ToastService.show('Camera unavailable or permission denied. You can upload a QR image or enter the code manually.', 'warning');
                        });
                    });
                };

                vm.stopCamera = function () {
                    if (html5QrCode && vm.cameraRunning) {
                        html5QrCode.stop().then(function () {
                            html5QrCode.clear();
                            $scope.$applyAsync(function () { vm.cameraRunning = false; });
                        }).catch(function () {
                            $scope.$applyAsync(function () { vm.cameraRunning = false; });
                        });
                    }
                };

                vm.scanUploadedFile = function (input) {
                    if (!input.files || !input.files.length) return;
                    var file = input.files[0];
                    var fileScanner = new Html5Qrcode('qr-file-temp');
                    fileScanner.scanFile(file, true)
                        .then(function (decodedText) {
                            $scope.$applyAsync(function () {
                                vm.processPayload(decodedText);
                            });
                        })
                        .catch(function () {
                            $scope.$applyAsync(function () {
                                vm.scanResult = {
                                    result: 'INVALID_QR_CODE',
                                    message: 'Could not detect a valid QR code in the uploaded image.'
                                };
                                ToastService.show('No QR code detected in image.', 'danger');
                            });
                        })
                        .finally(function () {
                            input.value = '';
                        });
                };

                $scope.$on('$destroy', function () {
                    if (html5QrCode && vm.cameraRunning) {
                        html5QrCode.stop().catch(function () {});
                    }
                });
            }
        ]);
})();
