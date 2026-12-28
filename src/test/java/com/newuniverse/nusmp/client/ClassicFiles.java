package com.newuniverse.nusmp.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Where a look is kept: in the main jar, or in the Classic Looks add-on once nothing draws it any more. */
public final class ClassicFiles {
    private ClassicFiles() {}

    /** The file itself, or its copy in the add-on when only that one is there. */
    public static Path at(Path main) {
        Path old = Path.of(main.toString().replace('\\', '/').replace("src/main/resources", "src/classic/resources"));
        return Files.exists(main) || !Files.exists(old) ? main : old;
    }

    /** The files of a folder in both places. */
    public static Stream<Path> list(Path main) throws IOException {
        Path old = Path.of(main.toString().replace('\\', '/').replace("src/main/resources", "src/classic/resources"));
        if (!Files.isDirectory(old)) return Files.list(main);
        return Files.isDirectory(main) ? Stream.concat(Files.list(main), Files.list(old)) : Files.list(old);      // git keeps no empty folder
    }
}
