package org.delcom.ifs25051springbootscicard.domain.gateway;

import java.io.InputStream;

public interface FileStorage {
    String store(InputStream input, String originalFilename);
}
