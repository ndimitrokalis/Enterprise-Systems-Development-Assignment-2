package com.example.lostandfoundapp.repositories;

import com.example.lostandfoundapp.entities.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Integer> {

    List<Report> findByReportType(String reportType);

    List<Report> findByGeneratedBy(String generatedBy);
}