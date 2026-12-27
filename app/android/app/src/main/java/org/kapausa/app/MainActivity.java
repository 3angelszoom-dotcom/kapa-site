package org.kapausa.app;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(KapaSharePlugin.class);   // 공유 → KAPA 로 받은 스크린샷
        super.onCreate(savedInstanceState);
    }
}
