package com.rentguard.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

/**
 * EasyExcel房源导出VO
 * 定义Excel表头和列宽
 */
@Data
public class HouseExportVo {

    @ExcelProperty("房源ID")
    @ColumnWidth(12)
    private Long id;

    @ExcelProperty("房源标题")
    @ColumnWidth(30)
    private String title;

    @ExcelProperty("详细地址")
    @ColumnWidth(40)
    private String address;

    @ExcelProperty("所属区域")
    @ColumnWidth(15)
    private String district;

    @ExcelProperty("月租金(元)")
    @ColumnWidth(12)
    private BigDecimal rent;

    @ExcelProperty("面积(m^2)")
    @ColumnWidth(10)
    private BigDecimal area;

    @ExcelProperty("户型")
    @ColumnWidth(12)
    private String houseType;

    @ExcelProperty("楼层信息")
    @ColumnWidth(15)
    private String floorInfo;

    @ExcelProperty("装修情况")
    @ColumnWidth(12)
    private String decoration;

    @ExcelProperty("朝向")
    @ColumnWidth(12)
    private String orientation;

    @ExcelProperty("联系电话")
    @ColumnWidth(15)
    private String contactPhone;

    @ExcelProperty("状态")
    @ColumnWidth(10)
    private String statusName;

    @ExcelProperty("创建时间")
    @ColumnWidth(20)
    private String createTime;
}