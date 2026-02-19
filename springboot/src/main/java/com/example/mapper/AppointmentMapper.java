package com.example.mapper;

import com.example.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AppointmentMapper {
    
    int insert(Appointment appointment);
    
    int deleteById(Integer id);
    
    int updateById(Appointment appointment);
    
    Appointment selectById(Integer id);
    
    List<Appointment> selectAll(Appointment appointment);
} 