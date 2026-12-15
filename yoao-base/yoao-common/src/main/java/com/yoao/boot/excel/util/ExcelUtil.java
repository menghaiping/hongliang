package com.yoao.boot.excel.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.excel.annotation.ExcelSelected;
import com.yoao.boot.excel.annotation.ExcelSelectedResolve;
import com.yoao.boot.excel.handle.SelectedSheetWriteHandler;
import com.yoao.boot.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.util.*;


/**
 * excel工具类
 *
 * @author: wu
 * @date: 2020-08-07
 */
public class ExcelUtil {


    /**
     * 导入参数 默认第二行
     */
    public static int ROW = GlobalConstant.Number.ONE_INT;
    /**
     * 导入参数 默认第一页
     */
    public static int SHEET = GlobalConstant.Number.ONE_INT;


    /**
     * excel导出
     *
     * @param response
     * @param excelName 文件名
     * @param clazz     映射类
     * @param data      映射类对应集合
     * @throws Exception
     */
    public static <T> void exportFun(HttpServletResponse response, String excelName, Class<T> clazz, List<T> data) throws Exception {
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
        String fileName = URLEncoder.encode(excelName.concat(".xlsx"), GlobalConstant.Sys.UTF8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName);
        EasyExcel.write(response.getOutputStream(), clazz)
                .excelType(ExcelTypeEnum.XLSX)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet(safeSheetName(excelName)).doWrite(data);
    }

    /**
     * excel导出 指定 数量
     *
     * @param response
     * @param excelName 文件名
     * @param clazz     映射类
     * @param data      映射类对应集合
     * @throws Exception
     */
    public static <T> void exportFun(HttpServletResponse response, String excelName, Class<T> clazz, List<T> data, int count) throws Exception {
        if (null == data) {
            data = Collections.emptyList();
        }
        if (data.size() > count) {
            throw new BizException("最多只能导出" + count + "条，当前条数已超出限制！请分批多次导出！");
        }
        ExcelUtil.exportFun(response, excelName, clazz, data);
    }

    /**
     * 导出指定列
     *
     * @param response
     * @param excelName
     * @param data
     * @throws Exception
     */
    public static <T> void exportFun(HttpServletResponse response, String excelName, List<List<String>> headList, List<List<String>> data) throws Exception {
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
        String fileName = URLEncoder.encode(excelName.concat(".xlsx"), GlobalConstant.Sys.UTF8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName);
        EasyExcel.write(response.getOutputStream())
                .excelType(ExcelTypeEnum.XLSX)
                .head(headList)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet(safeSheetName(excelName)).doWrite(data);
    }

    /**
     * 导入excel文件
     *
     * @param in
     * @param row       从excel的第几行开始读取
     * @param excelName excel文件名，sheet和文件名要一致
     * @return {@link List<T>}
     * @author cjz
     * @date 2021/5/21 16:46
     */
    public static <T> List<T> importFun(InputStream in, int row, Class<T> clazz, String excelName) {
        return EasyExcel.read(in).head(clazz).sheet(excelName).headRowNumber(row).doReadSync();
    }

    /**
     * 导入excel文件
     * 只读取第一页 sheet = 0 ,只读取第二页 sheet = 1
     * 第一行没有表头,从第一行开始读取   row = 0 ,第一行有表头,从第二行开始读取   row = 1
     *
     * @param in    {@link InputStream}
     * @param sheet {@link Integer}   指定读取某一页
     * @param row   {@link Integer}   起始行
     * @param clazz {@link Class}
     * @return {@link List<T>}
     * @author myk
     */
    public static <T> List<T> importFun(InputStream in, int sheet, int row, Class<T> clazz) {
        return EasyExcel.read(in)
                .head(clazz)
                .sheet(sheet)
                .headRowNumber(row)
                .doReadSync();
    }


    /**
     * 导入excel文件
     * <p>
     * 从第一页开始读取,读取全部页面,ps:(必须保证后面的页面 表头和第一页的一直)
     * 第一行没有表头,从第一行开始读取   row = 0  ,第一行有表头,从第二行开始读取   row = 1
     *
     * @param in    {@link InputStream}
     * @param row   {@link Integer}   行号
     * @param clazz {@link Class}
     * @return {@link List<T>}
     * @author myk
     */
    public static <T> List<T> importFun(InputStream in, int row, Class<T> clazz) {
        return EasyExcel.read(in)
                .head(clazz)
                .headRowNumber(row)
                .doReadAllSync();
    }

    /**
     * 导入excel文件
     * ps: 默认是只读取第一页,从第二行开始
     *
     * @param in    {@link InputStream}
     * @param clazz {@link Class}
     * @return {@link List<T>}
     * @author myk
     */
    public static <T> List<T> importFun(InputStream in, Class<T> clazz) {
        return ExcelUtil.importFun(in, SHEET, ROW, clazz);
    }

    /**
     * excel导出下拉列表包含列导出
     *
     * @param response
     * @param excelName 文件名
     * @param clazz     映射类
     * @param data      映射类对应集合
     * @throws Exception
     */
    public static <T> void exportSelectFun(HttpServletResponse response, String excelName, Class<T> clazz, List<T> data, int count) throws Exception {
        if (null == data) {
            data = Collections.emptyList();
        }
        if (data.size() > count) {
            throw new BizException("最多只能导出" + count + "条，当前条数已超出限制！请分批多次导出！");
        }
        ExcelUtil.exportSelectFun(response, excelName, clazz, data);
    }

    /**
     * 解析表头类中的下拉注解
     *
     * @param head 表头类
     * @param <T>  泛型
     * @return Map<下拉框列索引, 下拉框内容> map
     */
    public static <T> Map<Integer, ExcelSelectedResolve> resolveSelectedAnnotation(Class<T> head) {
        Map<Integer, ExcelSelectedResolve> selectedMap = new HashMap<>(16);
        // getDeclaredFields(): 返回全部声明的属性；getFields(): 返回public类型的属性
        Field[] fields = head.getDeclaredFields();
        // 移除serialVersionUID字段
        Field[] filteredFields = Arrays.stream(fields)
                .filter(field -> !"serialVersionUID".equals(field.getName()))
                .toArray(Field[]::new);
        for (int i = 0; i < filteredFields.length; i++) {
            Field field = filteredFields[i];
            // 解析注解信息
            ExcelSelected selected = field.getAnnotation(ExcelSelected.class);
            ExcelProperty property = field.getAnnotation(ExcelProperty.class);
            if (selected != null) {
                ExcelSelectedResolve excelSelectedResolve = new ExcelSelectedResolve();
                // 处理下拉框内容
                String[] source = excelSelectedResolve.resolveSelectedSource(selected);
                if (source != null && source.length > 0) {
                    excelSelectedResolve.setSource(source);
                    excelSelectedResolve.setFirstRow(selected.firstRow());
                    excelSelectedResolve.setLastRow(selected.lastRow());
                    if (property != null && property.index() >= 0) {
                        selectedMap.put(property.index(), excelSelectedResolve);
                    } else {
                        selectedMap.put(i, excelSelectedResolve);
                    }
                }
            }
        }
        return selectedMap;
    }

    /**
     * excel导出下拉列表包含列导出
     *
     * @param response
     * @param excelName 文件名
     * @param clazz     映射类
     * @param data      映射类对应集合
     * @throws Exception
     */
    public static <T> void exportSelectFun(HttpServletResponse response, String excelName, Class<T> clazz, List<T> data) throws Exception {
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
        String fileName = URLEncoder.encode(excelName.concat(".xlsx"), GlobalConstant.Sys.UTF8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName);
        Map<Integer, ExcelSelectedResolve> selectedMap = resolveSelectedAnnotation(clazz);
        EasyExcel.write(response.getOutputStream(), clazz)
                .excelType(ExcelTypeEnum.XLSX)
                //列宽自适应
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                //下拉列表选项处理
                .registerWriteHandler(new SelectedSheetWriteHandler(selectedMap))
                .sheet(safeSheetName(excelName)).doWrite(data);
    }

    /**
     * excel导出不定列数据
     *
     * @param response
     * @param excelName 文件名
     * @param data      映射类对应集合
     * @throws Exception
     */
    public static <T> void exportNotColumn(HttpServletResponse response, String excelName, List<T> data) throws Exception {
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
        String fileName = URLEncoder.encode(excelName.concat(".xlsx"), GlobalConstant.Sys.UTF8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName);
        EasyExcel.write(response.getOutputStream())
                .excelType(ExcelTypeEnum.XLSX)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet(safeSheetName(excelName)).doWrite(data);
    }

    /**
     * 生成合法的sheet名称：Excel sheet名不允许包含 \ / ? * [ ] : 等字符，
     * 文件名带时间戳(含冒号)时直接使用会导致POI抛 IllegalArgumentException 使导出失败
     *
     * @param name 原始名称
     * @return 合法化的sheet名称
     */
    private static String safeSheetName(String name) {
        return WorkbookUtil.createSafeSheetName(name);
    }

    /**
     * 判断导入的excel和模版表头是否一致
     *
     * @param InputStream1
     * @param InputStream2
     * @return {@link boolean}
     * @author CYS
     * @date 2025/4/11 9:15
     */
    public static Boolean areHeadersEqual(InputStream InputStream1, InputStream InputStream2) {
        try (Workbook workbook1 = WorkbookFactory.create(InputStream1);
             Workbook workbook2 = WorkbookFactory.create(InputStream2)) {
            Sheet sheet1 = workbook1.getSheetAt(0); // 假设只比较第一个sheet
            Sheet sheet2 = workbook2.getSheetAt(0); // 同样只比较第一个sheet

            Row headerRow1 = sheet1.getRow(0); // 获取第一行作为表头
            Row headerRow2 = sheet2.getRow(0); // 获取第一行作为表头

            if (headerRow1 == null || headerRow2 == null) {
                throw new RuntimeException("导入表头信息不存在，请检查！");
            }

            List<String> headers1 = getHeaderCells(headerRow1);
            List<String> headers2 = getHeaderCells(headerRow2);

            if (headers1.size() != headers2.size()) {
                return false; // 表头数量不一致，直接返回false
            }

            for (int i = 0; i < headers1.size(); i++) {
                if (!headers1.get(i).equals(headers2.get(i))) {
                    return false; // 表头内容不一致，返回false
                }
            }
            return true; // 所有表头都一致，返回true
        } catch (Exception e) {
            throw new RuntimeException("Excel处理失败", e);
        }
    }

    private static List<String> getHeaderCells(Row row) {
        List<String> cells = new ArrayList<>();
        for (Cell cell : row) {
            cells.add(cell.getStringCellValue()); // 获取单元格内容作为表头内容
        }
        return cells;
    }
    public static <T> List<T> readExcelToOptionsList(InputStream in, Class<T> clazz, int optionsIndex) {
        return ExcelUtil.readExcelToOptionsList(in, SHEET, ROW, clazz,optionsIndex);
    }
    /**
     * 导入excel文件
     * 题库批量导入（选项不定数量）
     *
     * @param in    {@link InputStream}
     * @param sheetIndex {@link Integer}   指定读取某一页
     * @param startRow   {@link Integer}   起始行
     * @param clazz {@link Class}
     * @param optionsIndex {@link Integer} 从第几列开始
     * @return {@link List<T>}
     * @author tdd
     */
    public static <T> List<T> readExcelToOptionsList(InputStream in, int sheetIndex, int startRow, Class<T> clazz, int optionsIndex) {
        List<T> list = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(in)) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                T obj = clazz.newInstance();
                Method setTitleType = clazz.getMethod("setTitleTypeName", String.class);
                Method setBelongGroup = clazz.getMethod("setBelongGroupName", String.class);
                Method setTitleStemName = clazz.getMethod("setTitleStemName", String.class);
                Method setAnswer = clazz.getMethod("setAnswer", String.class);
                Method setAnalysis = clazz.getMethod("setAnalysis", String.class);
                Method setOptions = clazz.getMethod("setOptions", List.class);
                setTitleType.invoke(obj, getStringValue(row.getCell(0)));
                setBelongGroup.invoke(obj, getStringValue(row.getCell(1)));
                setTitleStemName.invoke(obj, getStringValue(row.getCell(2)));
                setAnswer.invoke(obj, getStringValue(row.getCell(3)));
                setAnalysis.invoke(obj, getStringValue(row.getCell(4)));
                List<String> options = new ArrayList<>();
                for (int j = optionsIndex; j < row.getLastCellNum(); j++) {
                    String firstRowFifthColumnValue = getStringValue(sheet.getRow(0).getCell(j)); //获取对应的选项列
                    String optionLetter = firstRowFifthColumnValue.replaceAll("选项", ""); // 去掉“选项”，只保留字母
                    String optionValue = getStringValue(row.getCell(j)); //获取对应的选项值
                    options.add(optionLetter + "." + optionValue);
                }
                setOptions.invoke(obj, options);
                list.add(obj);
            }
        } catch (IOException | InstantiationException | IllegalAccessException | NoSuchMethodException |
                 InvocationTargetException e) {
            e.printStackTrace();
        }
        return list;
    }
    private static String getStringValue(Cell cell) {
        if(cell == null){
            return "";
        }
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue();
    }
}

