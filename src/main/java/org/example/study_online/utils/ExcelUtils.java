package org.example.study_online.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.example.study_online.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

public class ExcelUtils {

    /**
     * 解析用户 Excel 文件（用于管理员批量导入）
     * 格式：账号、姓名、角色
     */
    public static List<User> parseExcel(MultipartFile file) throws Exception {
        List<User> list = new ArrayList<>();
        List<String> accounts = parseExcelColumn(file, 0);
        List<String> names = parseExcelColumn(file, 1);
        List<String> roles = parseExcelColumn(file, 2);
        
        for (int i = 0; i < accounts.size(); i++) {
            User user = new User();
            user.setAccount(accounts.get(i));
            user.setName(names.get(i));
            user.setRole(roles.get(i));
            list.add(user);
        }
        return list;
    }

    /**
     * 解析学生账号列表 Excel 文件（用于批量添加学生到班级）
     * 格式：仅需一列账号
     */
    public static List<String> parseStudentAccounts(MultipartFile file) throws Exception {
        return parseExcelColumn(file, 0);
    }

    /**
     * 通用方法：解析 Excel 指定列
     */
    private static List<String> parseExcelColumn(MultipartFile file, int columnIndex) throws Exception {
        List<String> list = new ArrayList<>();
        Workbook workbook;

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new IllegalArgumentException("只支持 Excel 文件");
        }
        
        if (filename.endsWith(".xlsx")) {
            workbook = new XSSFWorkbook(file.getInputStream());
        } else {
            workbook = new HSSFWorkbook(file.getInputStream());
        }

        Sheet sheet = workbook.getSheetAt(0);
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            Cell cell = row.getCell(columnIndex);
            if (cell != null) {
                list.add(cell.getStringCellValue().trim());
            }
        }
        workbook.close();
        return list;
    }
}
