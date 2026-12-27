package org.kapausa.app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 다른 앱에서 "공유 → KAPA"로 보낸 스크린샷을 받아 두었다가 사이트(JS)에 넘겨줌.
 * JS: Capacitor.Plugins.KapaShare.take() → { items: [{ b64, mime, name }] } (받으면 비움)
 *     addListener('shared', ...) → 앱이 켜져 있을 때 새로 공유받으면 알려 줌
 */
@CapacitorPlugin(name = "KapaShare")
public class KapaSharePlugin extends Plugin {
    private static final int MAX_ITEMS = 3;
    private static final int MAX_SIDE = 2400;   // 너무 큰 사진은 줄여서 보냄 (긴 변 기준)
    private final List<JSObject> pending = new ArrayList<>();

    @Override
    public void load() {
        if (getActivity() != null) handle(getActivity().getIntent());
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        if (handle(intent)) {
            JSObject d = new JSObject();
            d.put("count", pending.size());
            notifyListeners("shared", d, true);
        }
    }

    private boolean handle(Intent intent) {
        if (intent == null) return false;
        String action = intent.getAction();
        String type = intent.getType();
        if (type == null || !type.startsWith("image/")) return false;
        List<Uri> uris = new ArrayList<>();
        if (Intent.ACTION_SEND.equals(action)) {
            Uri u = Build.VERSION.SDK_INT >= 33 ? intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri.class) : intent.getParcelableExtra(Intent.EXTRA_STREAM);
            if (u != null) uris.add(u);
        } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            ArrayList<Uri> list = Build.VERSION.SDK_INT >= 33 ? intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri.class) : intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
            if (list != null) uris.addAll(list);
        } else return false;
        boolean got = false;
        synchronized (pending) {
            for (Uri u : uris) {
                if (pending.size() >= MAX_ITEMS) break;
                JSObject o = read(u);
                if (o != null) { pending.add(o); got = true; }
            }
        }
        // 같은 공유를 다시 처리하지 않게 비움
        intent.setAction(Intent.ACTION_MAIN);
        intent.removeExtra(Intent.EXTRA_STREAM);
        return got;
    }

    private JSObject read(Uri uri) {
        try {
            BitmapFactory.Options b = new BitmapFactory.Options();
            b.inJustDecodeBounds = true;
            try (InputStream in = getContext().getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in, null, b); }
            int side = Math.max(b.outWidth, b.outHeight), sample = 1;
            while (side / (sample * 2) >= MAX_SIDE) sample *= 2;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            Bitmap bmp;
            try (InputStream in = getContext().getContentResolver().openInputStream(uri)) { bmp = BitmapFactory.decodeStream(in, null, o); }
            if (bmp == null) return null;
            int w = bmp.getWidth(), h = bmp.getHeight(), m = Math.max(w, h);
            if (m > MAX_SIDE) { float f = (float) MAX_SIDE / m; bmp = Bitmap.createScaledBitmap(bmp, Math.round(w * f), Math.round(h * f), true); }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 88, out);
            JSObject r = new JSObject();
            r.put("b64", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
            r.put("mime", "image/jpeg");
            r.put("name", "screenshot-" + System.currentTimeMillis() + ".jpg");
            return r;
        } catch (Exception e) {
            return null;
        }
    }

    @PluginMethod
    public void take(PluginCall call) {
        JSArray arr = new JSArray();
        synchronized (pending) { for (JSObject o : pending) arr.put(o); pending.clear(); }
        JSObject r = new JSObject();
        r.put("items", arr);
        call.resolve(r);
    }
}
