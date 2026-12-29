package com.husamalaql.adhkar;

import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "InteractionFeedback")
public class InteractionFeedbackPlugin extends Plugin {
    @PluginMethod
    public void tap(PluginCall call) {
        Context context = getContext();
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        int ringerMode = audio != null ? audio.getRingerMode() : AudioManager.RINGER_MODE_SILENT;

        // احترام إعدادات الاهتزاز ونمط الرنين المحدد في النظام.
        boolean hapticsEnabled = readSystemSetting(Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 1;
        if (hapticsEnabled) {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(25);
                }
            }
        }

        // تشغيل نقرة النظام فقط عند تفعيل مؤثرات الصوت ووجود وضع الرنين العادي.
        boolean soundsEnabled = readSystemSetting(Settings.System.SOUND_EFFECTS_ENABLED, 1) == 1;
        if (soundsEnabled && audio != null
            && ringerMode == AudioManager.RINGER_MODE_NORMAL
            && audio.getStreamVolume(AudioManager.STREAM_SYSTEM) > 0) {
            audio.playSoundEffect(AudioManager.FX_KEY_CLICK);
        }
        call.resolve();
    }

    private int readSystemSetting(String name, int fallback) {
        try {
            return Settings.System.getInt(getContext().getContentResolver(), name);
        } catch (Settings.SettingNotFoundException error) {
            return fallback;
        }
    }
}
