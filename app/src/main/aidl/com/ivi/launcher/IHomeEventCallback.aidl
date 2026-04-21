// IHomeEventCallback.aidl
// 홈 버튼 이벤트를 수신하기 위한 콜백 인터페이스
package com.ivi.launcher;

interface IHomeEventCallback {
    /** 홈 버튼이 눌렸을 때 호출 */
    void onHomePressed();

    /** Dock의 특정 아이템이 선택됐을 때 호출 (appId 전달) */
    void onDockItemSelected(String appId);
}
