package com.example.monitoring.processor;

import com.example.monitoring.model.Transaction;

import java.util.regex.Pattern;

public class EthProcessor extends AbstractChainProcessor {

    private static final Pattern ETH_ADDRESS_PATTERN = Pattern.compile("0x[a-fA-F0-9]{40}");

    public EthProcessor() {
        super("ETH");
    }

    @Override
    public boolean isAddressValid(String address) {
        return ETH_ADDRESS_PATTERN.matcher(address).matches();
    }

    /**
     * ETH 风险规则：只对与我们监控地址相关的巨鲸交易（流入或流出）告警。
     * 策略原因：
     * 以太坊生态系统庞大且活跃，充斥着大量的 DeFi、NFT 等内部交易。
     * 如果对所有巨鲸活动都告警，会产生大量与我们自身资金无关的“噪音”。
     * 因此，此策略聚焦于最核心的风险：我们自己的监控地址是否发生了大额资金变动。
     */
    @Override
    public AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction) {
        // 判断条件：是巨鲸交易，并且交易方向是流入或流出我们的监控地址
        if (isWhale && (direction.equals("Inflow") || direction.equals("Outflow"))) {
            return new AlertResult(true, "ETH 巨鲸" + direction.toLowerCase() + "告警 (" + tx.amount() + " ETH)，请关注我方地址资金变动。");
        }
        
        if (isWhale) {
            return new AlertResult(false, "第三方巨鲸交易，无需告警。");
        }
        
        return new AlertResult(false, "非巨鲸交易，无需告警。");
    }
}
