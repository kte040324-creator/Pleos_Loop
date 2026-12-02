package com.loop.pleos

import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import org.json.JSONObject

/**
 * 차량 연결부 (화면 ↔ 차).
 *
 * 화면(loop.html)은 차량 값을 VEH 객체를 통해서만 읽는다.
 *  - 에뮬레이터 시연: 아무 값도 넣지 않으므로 화면 안 시뮬레이션이 그대로 동작한다.
 *  - 실차 연결 시:
 *    1) 차 → 화면: Vehicle SDK의 기어·속도·연료 콜백에서 [push]를 부르면
 *       window.LoopVehicle.update({gear, speed, fuel})로 화면에 전달된다.
 *    2) 화면 → 차: 구간을 출발할 때 화면이 [navigate]를 부른다.
 *       여기서 NaviHelper SDK로 목적지를 Pleos 내비에 넘기면 된다.
 *
 * 지금은 Vehicle SDK / NaviHelper SDK를 연결하지 않았다(로그만 남김).
 */
class VehicleBridge(private val web: WebView) {

    /** 화면 → 차: 다음 목적지. json = {"name":..., "pid":..., "ll":[lng, lat] 또는 null} */
    @JavascriptInterface
    fun navigate(json: String) {
        Log.i(TAG, "navigate $json")
        // TODO(실차): NaviHelper SDK로 목적지 전달
    }

    /** 차 → 화면: Vehicle SDK 콜백에서 호출. gear = "P" | "D" | "R" | "N", speed = km/h, fuel = % */
    fun push(gear: String? = null, speed: Double? = null, fuel: Double? = null) {
        val o = JSONObject()
        if (gear != null) o.put("gear", gear)
        if (speed != null) o.put("speed", speed)
        if (fuel != null) o.put("fuel", fuel)
        web.post { web.evaluateJavascript("window.LoopVehicle&&LoopVehicle.update($o)", null) }
    }

    companion object { private const val TAG = "LoopVehicle" }
}
