// IHomeEventService.aidl
// 홈 버튼/Dock 이벤트를 외부 앱으로 전달하기 위한 AIDL 인터페이스
package com.ivi.launcher;

import com.ivi.launcher.IHomeEventCallback;

interface IHomeEventService {
    /** 클라이언트가 이벤트 콜백을 등록 */
    void registerCallback(IHomeEventCallback callback);

    /** 콜백 해제 */
    void unregisterCallback(IHomeEventCallback callback);

    /** 현재 활성화된 앱(또는 영역) ID 반환 */
    String getActiveAppId();
}
