package com.zhang.service;


import reactor.core.publisher.Flux;

import java.util.List;

public interface OllamaService {

    public String aiollamaChat(String msg);

    public Flux<String> aiollamaChatStream(String msg);

    public void doDoctorStream(String userName, String message);

}
