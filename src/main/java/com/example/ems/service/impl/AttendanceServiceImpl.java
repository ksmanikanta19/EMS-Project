package com.example.ems.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.AttendancePercentageResponse;
import com.example.ems.dto.AttendanceRequestDto;
import com.example.ems.dto.AttendanceResponseDto;
import com.example.ems.dto.MonthlyAttendanceSummary;
import com.example.ems.entity.Attendance;
import com.example.ems.entity.AttendanceStatus;
import com.example.ems.entity.Employee;
import com.example.ems.exception.AttendanceNotFoundException;
import com.example.ems.exception.DuplicateAttendanceException;
import com.example.ems.exception.EmployeeNotFoundException;
import com.example.ems.repository.AttendanceRepository;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.service.AttendanceService;

@Service
@Transactional(readOnly = true)
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public AttendanceResponseDto addAttendance(AttendanceRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Attendance request cannot be null");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setCheckIn(request.getCheckIn());
        attendance.setCheckOut(request.getCheckOut());
        attendance.setStatus(request.getStatus());

        validateAttendanceTime(attendance);

        boolean alreadyExists = attendanceRepository.existsByEmployeeIdAndAttendanceDate(
                request.getEmployeeId(),
                request.getAttendanceDate());

        if (alreadyExists) {
            throw new DuplicateAttendanceException(
                    "Attendance already exists for employee ID " + request.getEmployeeId()
                            + " on " + request.getAttendanceDate());
        }

        Attendance savedAttendance = attendanceRepository.save(attendance);
        return convertToDto(savedAttendance);
    }

    @Override
    public List<AttendanceResponseDto> getAllAttendance() {
        return attendanceRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<AttendanceResponseDto> getAttendanceByEmployee(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
        }
        return attendanceRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public AttendanceResponseDto getAttendanceById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Attendance ID is required");
        }
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance not found with id: " + id));

        return convertToDto(attendance);
    }

    @Override
    @Transactional
    public AttendanceResponseDto updateAttendance(Long id, AttendanceRequestDto request) {
        if (id == null) {
            throw new IllegalArgumentException("Attendance ID is required");
        }
        if (request == null) {
            throw new IllegalArgumentException("Attendance request cannot be null");
        }

        Attendance existing = attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance not found with id: " + id));

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        existing.setEmployee(employee);
        existing.setAttendanceDate(request.getAttendanceDate());
        existing.setCheckIn(request.getCheckIn());
        existing.setCheckOut(request.getCheckOut());
        existing.setStatus(request.getStatus());

        validateAttendanceTime(existing);

        boolean duplicate = attendanceRepository.existsByEmployeeIdAndAttendanceDateAndIdNot(
                request.getEmployeeId(),
                request.getAttendanceDate(),
                id);

        if (duplicate) {
            throw new DuplicateAttendanceException(
                    "Attendance already exists for employee ID " + request.getEmployeeId()
                            + " on " + request.getAttendanceDate());
        }

        Attendance updatedAttendance = attendanceRepository.save(existing);
        return convertToDto(updatedAttendance);
    }

    @Override
    public List<AttendanceResponseDto> getAttendanceByDate(LocalDate attendanceDate) {
        if (attendanceDate == null) {
            throw new IllegalArgumentException("Attendance date is required");
        }
        return attendanceRepository.findByAttendanceDate(attendanceDate)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<AttendanceResponseDto> getAttendanceBetweenDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        return attendanceRepository.findByAttendanceDateBetween(startDate, endDate)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<AttendanceResponseDto> getMonthlyAttendance(Long employeeId, int year, int month) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        return attendanceRepository.findByEmployeeIdAndAttendanceDateBetween(employeeId, startDate, endDate)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public long countAttendanceByStatus(Long employeeId, AttendanceStatus status) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("Attendance status is required");
        }
        return attendanceRepository.countByEmployeeIdAndStatus(employeeId, status);
    }

    @Override
    public long getMonthlyStatusCount(Long employeeId, LocalDate startDate, LocalDate endDate, AttendanceStatus status) {
        return attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                employeeId, startDate, endDate, status);
    }

    @Override
    public MonthlyAttendanceSummary getMonthlyAttendanceSummary(Long employeeId, int year, int month) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        long present = getMonthlyStatusCount(employeeId, startDate, endDate, AttendanceStatus.PRESENT);
        long late = getMonthlyStatusCount(employeeId, startDate, endDate, AttendanceStatus.LATE);
        long absent = getMonthlyStatusCount(employeeId, startDate, endDate, AttendanceStatus.ABSENT);

        return new MonthlyAttendanceSummary(employeeId, year, month, present, late, absent);
    }

    @Override
    public long getTotalAttendanceBetweenDates(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.countByEmployeeIdAndAttendanceDateBetween(employeeId, startDate, endDate);
    }

    @Override
    public AttendancePercentageResponse getAttendancePercentage(Long employeeId, int year, int month) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        long present = getMonthlyStatusCount(employeeId, startDate, endDate, AttendanceStatus.PRESENT);
        long total = getTotalAttendanceBetweenDates(employeeId, startDate, endDate);

        double percentage = 0.0;
        if (total > 0) {
            percentage = ((double) present / total) * 100.0;
        }
        percentage = Math.round(percentage * 100.0) / 100.0;

        return new AttendancePercentageResponse(employeeId, year, month, present, total, percentage);
    }

    private AttendanceResponseDto convertToDto(Attendance attendance) {
        if (attendance == null) {
            return null;
        }

        Employee employee = attendance.getEmployee();
        Long employeeId = employee != null ? employee.getId() : null;
        String employeeCode = employee != null ? employee.getEmployeeCode() : null;
        String employeeName = employee != null ? employee.getFullName() : null;

        return new AttendanceResponseDto(
                attendance.getId(),
                employeeId,
                employeeCode,
                employeeName,
                attendance.getAttendanceDate(),
                attendance.getCheckIn(),
                attendance.getCheckOut(),
                attendance.getStatus()
        );
    }

    @Override
    @Transactional
    public void deleteAttendance(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Attendance ID is required");
        }
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance not found with id: " + id));

        attendanceRepository.delete(attendance);
    }

    private void validateAttendanceTime(Attendance attendance) {
        AttendanceStatus status = attendance.getStatus();

        if (status == AttendanceStatus.PRESENT
                || status == AttendanceStatus.LATE
                || status == AttendanceStatus.HALF_DAY) {

            if (attendance.getCheckIn() == null) {
                throw new IllegalArgumentException("Check-in time is required for status: " + status);
            }
            if (attendance.getCheckOut() == null) {
                throw new IllegalArgumentException("Check-out time is required for status: " + status);
            }
        }

        if (attendance.getCheckIn() != null
                && attendance.getCheckOut() != null
                && attendance.getCheckOut().isBefore(attendance.getCheckIn())) {

            throw new IllegalArgumentException("Check-out time cannot be before check-in time");
        }
    }
}
