package com.example.monitoring.processor;

import com.example.monitoring.model.Transaction;

public class BtcProcessor extends AbstractChainProcessor {

    public BtcProcessor() {
        super("BTC");
    }

    @Override
    public boolean isAddressValid(String address) {
        // Simplified check for P2PKH, P2SH, or Bech32 addresses
        return address.startsWith("1") || address.startsWith("3") || address.startsWith("bc1");
    }

    /**
     * BTC 风险规则：任何巨鲸交易（无论方向）都触发告警。
     * 策略原因：
     * BTC 被视为“数字黄金”，是整个加密市场的风向标。
     * 任何一笔巨鲸级别的 BTC 转账，即使与我们自己的地址无关，也可能是一个强烈的市场信号，
     * 例如：机构入场、大户在交易所充提、场外交易(OTC)等。
     * 这些事件本身就具有极高的情报价值，可能影响市场价格和情绪，因此需要全部捕获。
     */
    @Override
    public AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction) {
        if (isWhale) {
            return new AlertResult(true, "BTC 巨鲸交易告警 (" + tx.amount() + " BTC)，市场可能出现波动。");
        }
        return new AlertResult(false, "非巨鲸交易，无需告警。");
    }
}
