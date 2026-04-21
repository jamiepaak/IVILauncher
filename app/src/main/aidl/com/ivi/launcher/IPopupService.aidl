// 팝업 서비스 인터페이스 (AIDL)
// 외부 앱이 IVI 공통 팝업 UI를 요청하는 진입점
package com.ivi.launcher;

import com.ivi.launcher.IPopupCallback;

interface IPopupService {
    // 확인/취소 다이얼로그 표시
    void showConfirm(String title, String msg, String callbackId, IPopupCallback callback);
    // 알림 다이얼로그 표시 (확인 버튼 하나)
    void showAlert(String title, String msg);
    // 토스트 메시지 표시 (duration: 밀리초)
    void showToast(String msg, int duration);
    // 바텀 시트 목록 선택
    void showBottomSheet(String title, in String[] items, String callbackId, IPopupCallback callback);
    // 현재 팝업 강제 닫기
    void dismiss();
}
