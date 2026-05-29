package com.example.monitoring.processor;

import com.example.monitoring.model.Transaction;

public class SolProcessor extends AbstractChainProcessor {

    public SolProcessor() {
        super("SOL");
    }

    @Override
    public boolean isAddressValid(String address) {
        // Simplified check: Solana addresses are Base58 encoded and typically between 32 and 44 characters.
        // A real implementation would use a Solana library for accurate validation.
        return address.matches("[1-9A-HJ-NP-Za-km-z]+") && address.length() >= 32 && address.length() <= 44;
    }

    /**
     * SOL 风险规则：只对从我们监控地址发生的【巨鲸流出】交易进行告警。
     *
     * @param tx        交易详情
     * @param isWhale   是否为巨鲸交易
     * @param direction 交易方向
     * @return 告警结果
     *
     * 策略原因：
     * 这是一种更严格、更聚焦于“危险信号”的策略。
     * 大额资金流入（Inflow）通常被视为积极信号，无需立即告警。
     * 而大额资金流出（Outflow）则可能是资产被转移、被盗或项目方重大平仓的信号，
     * 风险等级最高，需要立即响应和调查。
     */
    @Override
    public AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction) {
        // 判断条件：是巨鲸交易，并且交易方向是“流出”
        if (isWhale && direction.equals("Outflow")) {
            return new AlertResult(true, "高风险告警：检测到 SOL 巨鲸资金流出 (" + tx.amount() + " SOL)，请立即核实！");
        }

        if (isWhale) {
            return new AlertResult(false, "巨鲸交易非流出方向，风险等级较低，无需告警。");
        }

        return new AlertResult(false, "非巨鲸交易，无需告警。");
    }
}
