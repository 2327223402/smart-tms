package com.zeroone.star.ai.doc.service;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 描述：单据类型与字段定义的注册表，驱动 OCR 结构化提取与复核校验
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Component
public class DocSchemaRegistry {

    /**
     * 单据字段定义
     *
     * @param key   字段编码（模型输出的 JSON key）
     * @param label 字段中文名
     */
    public record FieldDef(String key, String label) {
    }

    /**
     * 单据类型定义
     *
     * @param code         单据类型编码
     * @param name         单据类型名称
     * @param fields       全部待提取字段
     * @param requiredKeys 必填字段编码（缺失即转人工复核）
     */
    public record DocSchema(String code, String name, List<FieldDef> fields, List<String> requiredKeys) {
        /**
         * 根据字段编码取中文名，未知编码返回 null
         */
        public String fieldLabel(String key) {
            if (key == null) {
                return null;
            }
            for (FieldDef field : fields) {
                if (field.key().equals(key)) {
                    return field.label();
                }
            }
            return null;
        }
    }

    private static final Map<String, DocSchema> SCHEMAS = buildSchemas();

    private static Map<String, DocSchema> buildSchemas() {
        Map<String, DocSchema> map = new LinkedHashMap<>();

        map.put("WAYBILL", new DocSchema(
                "WAYBILL",
                "道路运输运单",
                List.of(
                        new FieldDef("waybillNo", "运单号"),
                        new FieldDef("shipper", "发货方（托运人）"),
                        new FieldDef("shipperPhone", "发货方电话"),
                        new FieldDef("consignee", "收货方"),
                        new FieldDef("consigneePhone", "收货方电话"),
                        new FieldDef("origin", "起运地"),
                        new FieldDef("destination", "目的地"),
                        new FieldDef("goodsName", "货物名称"),
                        new FieldDef("quantity", "货物数量"),
                        new FieldDef("weight", "重量（吨）"),
                        new FieldDef("freight", "运费（元）"),
                        new FieldDef("shipDate", "发货日期"),
                        new FieldDef("carrier", "承运方/承运车辆"),
                        new FieldDef("remark", "备注")
                ),
                List.of("waybillNo", "shipper", "consignee", "freight")
        ));

        map.put("EXPENSE", new DocSchema(
                "EXPENSE",
                "费用报销单",
                List.of(
                        new FieldDef("reimburseNo", "报销单号"),
                        new FieldDef("applicant", "报销人"),
                        new FieldDef("department", "所属部门"),
                        new FieldDef("expenseType", "费用类型"),
                        new FieldDef("amount", "报销金额（元）"),
                        new FieldDef("occurDate", "费用发生日期"),
                        new FieldDef("invoiceCount", "发票张数"),
                        new FieldDef("reason", "报销事由"),
                        new FieldDef("payee", "收款人"),
                        new FieldDef("payAccount", "收款账号"),
                        new FieldDef("approver", "审批人"),
                        new FieldDef("remark", "备注")
                ),
                List.of("reimburseNo", "applicant", "amount")
        ));

        return Collections.unmodifiableMap(map);
    }

    /**
     * 按单据类型编码获取定义（大小写不敏感），未支持的类型返回 null
     */
    public DocSchema get(String code) {
        if (code == null) {
            return null;
        }
        return SCHEMAS.get(code.trim().toUpperCase());
    }

    /**
     * 全部已支持的单据类型
     */
    public Collection<DocSchema> all() {
        return SCHEMAS.values();
    }
}