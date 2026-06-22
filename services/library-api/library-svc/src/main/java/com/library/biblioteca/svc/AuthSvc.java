package com.library.biblioteca.svc;

import com.library.biblioteca.svc.dto.AuthDto;

public interface AuthSvc {

    AuthDto register(AuthDto request);

    AuthDto login(AuthDto request);
}
