package com.example.tmp.repository.projection;

import com.example.tmp.enums.Status;

public interface DocCountByStatusProj {
        Status getStatus();

        Integer getCount();
}
