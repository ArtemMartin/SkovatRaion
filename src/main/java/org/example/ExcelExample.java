package org.example;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.example.Main.*;

public class ExcelExample {
    private static final String fileName = "Plan_OPP.xlsx";
    private static final List<String> listCelei = new ArrayList<>();

    public static void generateExcel() {

        if (Main.mapOSMapTimeExpenditure.isEmpty()) {
            System.out.println("Список задач пуст!!!");
            return;
        }
        if (!Main.listZelei.getList().isEmpty()) {
            for (Zel zel : Main.listZelei.getList()) {
                listCelei.add(zel.getName());
            }
        } else {
            System.out.println("Список целей пуст!!!");
            return;
        }
        // Получаем текущую дату и время
        LocalDateTime now = LocalDateTime.now();
        // Создаём форматер с нужным шаблоном
        // Шаблон: HH:MM dd:MM:yyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH.mm dd.MM.yyyy");
        // Форматируем объект в строку
        String formattedDateTime = formatter.format(now);

        // Создаем книгу и лист
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("<<< План ОПП на " + formattedDateTime + " >>>");

            // Создаем шрифт
            Font headerFont = workbook.createFont();
            headerFont.setFontHeightInPoints((short) 18);
            headerFont.setBold(true);
            headerFont.setFontName("Bahnschrift Light");

            // Создаем стиль для заголовка
            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
            headerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            // Отступы (инденты) по 2 символа слева и справа
            headerCellStyle.setIndention((short) 2);
            headerCellStyle.setBorderTop(BorderStyle.THIN);
            headerCellStyle.setBorderBottom(BorderStyle.THIN);
            headerCellStyle.setBorderLeft(BorderStyle.THIN);
            headerCellStyle.setBorderRight(BorderStyle.THIN);

            // Создаем стиль для данных
            Font dataFont = workbook.createFont();
            dataFont.setFontHeightInPoints((short) 16);
            dataFont.setFontName("Bahnschrift Light");

            CellStyle dataCellStyle = workbook.createCellStyle();
            dataCellStyle.setFont(dataFont);
            dataCellStyle.setAlignment(HorizontalAlignment.CENTER);
            dataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataCellStyle.setIndention((short) 2);
            dataCellStyle.setBorderTop(BorderStyle.THIN);
            dataCellStyle.setBorderBottom(BorderStyle.THIN);
            dataCellStyle.setBorderLeft(BorderStyle.THIN);
            dataCellStyle.setBorderRight(BorderStyle.THIN);
            //dataCellStyle.setWrapText(true);

            // Заголовок
            Row headerRow2 = sheet.createRow(0);
            String[] headers2 = {"План ОПП на ", formattedDateTime};
            for (int i = 0; i < headers2.length; i++) {
                Cell cell = headerRow2.createCell(i);
                cell.setCellValue(headers2[i]);
                cell.setCellStyle(headerCellStyle);
            }

            //заголовок таблицы
            Row headerRow = sheet.createRow(1);
            String[] headersPromeg = new String[listCelei.size()];
            for (int i = 0; i < listCelei.size(); i++) {
                headersPromeg[i] = listCelei.get(i);
            }
            String[] headers = new String[headersPromeg.length + 1];
            headers[0] = "Время/Цель";
            for (int i = 1; i < headersPromeg.length + 1; i++) {
                headers[i] = headersPromeg[i - 1];
            }
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // Данные
            int rowNum = 2;
            List<List<String>> stroka = getStrokiData();
            for (int j = 0; j < stroka.size(); j++) {
                Row row = sheet.createRow(rowNum++);
                for (int k = 0; k < stroka.get(j).size(); k++) {
                    row.createCell(k).setCellValue(stroka.get(j).get(k));
                }
                // Применяем стиль ко всем ячейкам строки
                for (int i = 0; i < stroka.get(j).size(); i++) {
                    row.getCell(i).setCellStyle(dataCellStyle);
                }
            }

            // Автоподбор ширины столбцов (опционально, но красиво)
            for (int i = 0; i < Main.listZelei.getList().size() + 1; i++) {
                sheet.autoSizeColumn(i);
            }

            // Создаем стиль для данных
            Font dataFont2 = workbook.createFont();
            dataFont2.setFontHeightInPoints((short) 16);
            dataFont2.setFontName("Bahnschrift Light");

            CellStyle dataCellStyle2 = workbook.createCellStyle();
            dataCellStyle2.setFont(dataFont);

            Row rowAfterTable1 = sheet.createRow(rowNum);
            rowAfterTable1.createCell(0).setCellValue("В скобках за позывным расход на цель!!!");
            rowAfterTable1.getCell(0).setCellStyle(dataCellStyle2);
            rowNum++;
            rowNum++;

            //заголовок к огневым средствам
            String[] headersOS = {"Система", "Позывной", "Расход"};
            Row rowOS = sheet.createRow(rowNum);
            for (int i = 0; i < headersOS.length; i++) {
                Cell cell = rowOS.createCell(i);
                cell.setCellValue(headersOS[i]);
                cell.setCellStyle(headerCellStyle);
            }
            rowNum++;
            String nameOS;
            int rash;
            String tipOS;
            for (Map.Entry<String, Integer> osRash : getMapOSRashod(mapOSMapTimeExpenditure).entrySet()) {
                nameOS = osRash.getKey();
                rash = osRash.getValue();
                tipOS = getTipOS(nameOS, listOS);
                Row rowAfterTable2 = sheet.createRow(rowNum);
                rowAfterTable2.createCell(0).setCellValue(tipOS);
                rowAfterTable2.getCell(0).setCellStyle(dataCellStyle);
                rowAfterTable2.createCell(1).setCellValue(nameOS);
                rowAfterTable2.getCell(1).setCellStyle(dataCellStyle);
                rowAfterTable2.createCell(2).setCellValue(rash);
                rowAfterTable2.getCell(2).setCellStyle(dataCellStyle);
                rowNum++;
            }

            //заголовок к целям
            rowNum++;
            String[] headersAfterOS = {"№ Цели", "X", "Y"};
            Row rowAfterOS = sheet.createRow(rowNum);
            for (int i = 0; i < headersAfterOS.length; i++) {
                Cell cell = rowAfterOS.createCell(i);
                cell.setCellValue(headersAfterOS[i]);
                cell.setCellStyle(headerCellStyle);
            }
            rowNum++;
            for (int i = 0; i < Main.listZelei.getList().size(); i++) {
                rowAfterOS = sheet.createRow(rowNum);
                rowAfterOS.createCell(0).setCellValue(Main.listZelei.getList().get(i).getName());
                rowAfterOS.getCell(0).setCellStyle(dataCellStyle);
                rowAfterOS.createCell(1).setCellValue(Main.listZelei.getList().get(i).getX());
                rowAfterOS.getCell(1).setCellStyle(dataCellStyle);
                rowAfterOS.createCell(2).setCellValue(Main.listZelei.getList().get(i).getY());
                rowAfterOS.getCell(2).setCellStyle(dataCellStyle);
                rowNum++;
            }

            // Запись в файл
            try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
                workbook.write(fileOut);
            } catch (Exception ex) {
                Logger.getLogger(ExcelExample.class.getName()).info(ex.getMessage());
            }
            System.out.println("Файл успешно создан: " + fileName);
        } catch (Exception e) {
            Logger.getLogger(ExcelExample.class.getName()).info(e.getMessage());
        }
    }

    // Собираем строки данных
    public static List<List<String>> getStrokiData() {
        List<List<String>> rows = new ArrayList<>();
        for (Map.Entry<LocalTime, ZelNameRash> entry : getSortedMap().entrySet()) {
            LocalTime time = entry.getKey();
            ZelNameRash obj = entry.getValue();

            List<String> row = new ArrayList<>();
            row.add(time.toString());

            for (String cat : listCelei) {
                if (cat.equals(obj.getZel())) {
                    row.add(obj.getName() + "(" + obj.getRashod() + ")");
                } else {
                    row.add("-");
                }
            }
            rows.add(row);
        }
        return rows;
    }


    public static Map<LocalTime, ZelNameRash> getSortedMap() {
        String name;
        String zel;
        LocalTime time;
        int rashod;
        //для прреобразования времени
        String[] masTime;
        //для получения времени цели и расхода
        Map<String, ZelRash> mapTimeZelRash;
        //для дальнейше работы с мапом время цель позывной и расход
        Map<LocalTime, ZelNameRash> mapTimZlNamRash = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, ZelRash>> entry : mapOSMapTimeExpenditure.entrySet()) {
            name = entry.getKey();
            mapTimeZelRash = entry.getValue();
            for (Map.Entry<String, ZelRash> entry1 : mapTimeZelRash.entrySet()) {
                masTime = entry1.getKey().split(":");
                time = LocalTime.of(Integer.parseInt(masTime[0]), Integer.parseInt(masTime[1]));
                zel = entry1.getValue().getZel();
                rashod = entry1.getValue().getRash();
                mapTimZlNamRash.put(time, new ZelNameRash(zel, name, rashod));
            }
        }
        //сортируем задачи по времени
        Map<LocalTime, ZelNameRash> sortedMap = mapTimZlNamRash.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()) // Сортировка по ключам (LocalTime)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> {
                            return oldValue;
                        }, // Если ключи дублируются, оставляем старое значение
                        LinkedHashMap::new // Новая карта — LinkedHashMap сохраняет порядок
                ));
        return sortedMap;
    }
}
