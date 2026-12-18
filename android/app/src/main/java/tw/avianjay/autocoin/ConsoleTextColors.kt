package tw.avianjay.autocoin

import android.graphics.Color

internal object ConsoleTextColors {
    // 「領取結果：成功」至「確認方式」結尾，以及轉盤成功訊息中的 +X.XX。
    val claimSuccess = Color.rgb(0, 187, 0)

    // 「前景是」至該行結尾。
    val foregroundWarning = Color.rgb(255, 128, 0)

    // 進出直播間箭頭與名稱，以及目的標籤；「進房計數」。
    val roomNavigation = Color.rgb(0, 145, 0)

    // 「轉盤成功」與「今天還能轉 N 次」，以及「轉盤完成」與「冷卻 N 分鐘」。
    val wheelStatus = Color.rgb(2, 200, 116)

    // 「轉盤限粉絲」。
    val wheelFollowRequired = Color.rgb(255, 211, 6)

    // 「轉盤今天的次數用完了」及「沒有可領蝦幣目標」。
    val attentionWarning = Color.rgb(247, 80, 0)

    // 「轉盤沒有結果」。
    val wheelNoResult = Color.rgb(247, 80, 0)

    // 「開始」訊息。
    val startMessage = Color.rgb(0, 227, 227)

    // 「已停止」訊息。
    val stoppedMessage = Color.rgb(174, 0, 0)

    // 「選房依據」。
    val selectionReason = Color.rgb(0, 114, 227)

    // 「轉盤優先」與「蝦幣效率最高」。
    val selectionStrategy = Color.rgb(40, 148, 255)
}
