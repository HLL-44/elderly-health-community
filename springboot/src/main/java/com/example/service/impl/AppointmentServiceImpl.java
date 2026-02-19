package com.example.service.impl;

import com.example.entity.Appointment;
import com.example.mapper.AppointmentMapper;
import com.example.service.AppointmentService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;

    @Override
    public void add(Appointment appointment) {
        // 设置默认值
        if (appointment.getStatus() == null) {
            appointment.setStatus(0); // 默认待确认状态
        }
        if (appointment.getCreateTime() == null) {
            appointment.setCreateTime(new Date()); // 设置当前时间为创建时间
        }
        appointmentMapper.insert(appointment);
    }

    @Override
    public void deleteById(Integer id) {
        appointmentMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            appointmentMapper.deleteById(id);
        }
    }

    @Override
    public void updateById(Appointment appointment) {
        appointmentMapper.updateById(appointment);
    }

    @Override
    public Appointment selectById(Integer id) {
        return appointmentMapper.selectById(id);
    }

    @Override
    public List<Appointment> selectAll(Appointment appointment) {
        return appointmentMapper.selectAll(appointment);
    }

    @Override
    public PageInfo<Appointment> selectPage(Appointment appointment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Appointment> list = appointmentMapper.selectAll(appointment);
        return new PageInfo<>(list);
    }
} 