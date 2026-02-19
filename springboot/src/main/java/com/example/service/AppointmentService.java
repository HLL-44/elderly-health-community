package com.example.service;

import com.example.entity.Appointment;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface AppointmentService {
    void add(Appointment appointment);
    void deleteById(Integer id);
    void deleteBatch(List<Integer> ids);
    void updateById(Appointment appointment);
    Appointment selectById(Integer id);
    List<Appointment> selectAll(Appointment appointment);
    PageInfo<Appointment> selectPage(Appointment appointment, Integer pageNum, Integer pageSize);
} 