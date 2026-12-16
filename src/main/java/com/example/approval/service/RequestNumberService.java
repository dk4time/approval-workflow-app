package com.example.approval.service;
import org.springframework.stereotype.Service;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.UUID;
@Service public class RequestNumberService { public String next(){return "REQ-"+Year.now(ZoneOffset.UTC).getValue()+"-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();} }
