package com.re.session20.model.dto.response;
import lombok.*;

import java.util.List;

@Getter
@Setter @AllArgsConstructor @Builder
public class JwtResponse { private String access_token; private String refresh_token; }
