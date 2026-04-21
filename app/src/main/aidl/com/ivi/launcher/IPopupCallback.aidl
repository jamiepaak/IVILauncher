// 팝업 결과 콜백 인터페이스 (AIDL)
// 외부 앱에서 팝업 결과를 수신하기 위해 구현
package com.ivi.launcher;

interface IPopupCallback {
    // callbackId : showConfirm/showBottomSheet 호출 시 전달한 식별자
    // resultCode : PopupResult.CONFIRMED(1) / CANCELLED(0) / ITEM_SELECTED(2+)
    void onResult(String callbackId, int resultCode);
}
