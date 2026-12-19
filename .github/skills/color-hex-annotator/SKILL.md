---
name: color-hex-annotator
description: 在 Kotlin / Android 或其他程式碼中新增或修改顏色常數（如 Color.rgb(...)、Color.argb(...)、0xFF...）時，自動計算並附註 HEX 色碼。當使用者要求補顏色註解、整理色票常數、調整 ConsoleTextColors 或修改顏色定義時啟用。
---

## 附註規則
1. 針對 RGB 定義（例如 `Color.rgb(r, g, b)`），將各通道轉為兩位大寫十六進位，附上 `#RRGGBB` 註解（例如 `// #00BB00`）。
2. 針對含透明度的定義（例如 `Color.argb(a, r, g, b)`），附上 `#AARRGGBB` 與透明度說明，避免誤解為不透明色碼。
3. 若該行已有註解（例如中文說明），保留原本說明並加上 HEX（例如 `// 「領取結果：成功」...（#00BB00）`），不要覆蓋原有語意。
4. 若修改了數值（例如把 `187` 改成 `200`），必須同步更新 HEX 註解，不可殘留舊色碼。
5. 僅修改註解與明確要求的顏色定義，不更動常數名稱或無關邏輯。

## 輸出範例
```kotlin
internal object ConsoleTextColors {
    // 「領取結果：成功」至「確認方式」結尾，以及轉盤成功訊息中的 +X.XX。（#00BB00）
    val claimSuccess = Color.rgb(0, 187, 0)
}