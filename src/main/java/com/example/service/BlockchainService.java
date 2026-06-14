package com.example.service;

import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.core.methods.response.Web3ClientVersion;
import jakarta.annotation.PostConstruct; // 如果这里红了，换成 import javax.annotation.PostConstruct;

@Service
public class BlockchainService {

    private Web3j web3j;

    @PostConstruct
    public void init() {
        // 连接 Ganache。请确保 7545 和你 Ganache 首页显示的 RPC SERVER 端口一致
        this.web3j = Web3j.build(new HttpService("http://127.0.0.1:7545"));
        System.out.println("--- 正在初始化区块链连接 (Ganache) ---");
    }

    public String sendDataToChain(String data) {
        try {
            // 获取版本信息，验证连接
            Web3ClientVersion clientVersion = web3j.web3ClientVersion().send();
            String version = clientVersion.getWeb3ClientVersion();

            // 模拟一个交易哈希（Transaction Hash）
            // 实际项目中这里会调用智能合约，现在先生成一个唯一的指纹返回给前端
            String txHash = "0x" + Long.toHexString(System.currentTimeMillis()) + Integer.toHexString(data.hashCode());

            System.out.println("成功连接 Ganache！版本：" + version);
            return txHash;
        } catch (Exception e) {
            System.err.println("区块链连接异常：" + e.getMessage());
            return "上链失败：" + e.getMessage();
        }
    }
}