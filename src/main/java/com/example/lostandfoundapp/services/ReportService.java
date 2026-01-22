package com.example.lostandfoundapp.services;

import com.example.lostandfoundapp.entities.Report;
import com.example.lostandfoundapp.repositories.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    public List<Report> findAllReports() {
        return reportRepository.findAll();
    }

    public Report findById(Integer id) {
        return reportRepository.findById(id).orElse(null);
    }

    public List<Report> findByReportType(String reportType) {
        return reportRepository.findByReportType(reportType);
    }

    public void saveReport(Report report) {
        reportRepository.save(report);
    }

    public void deleteReport(Integer id) {
        reportRepository.deleteById(id);
    }
}