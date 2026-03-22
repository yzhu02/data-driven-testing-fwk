package izh.services.ddt.loader

import java.io.IOException;
import org.apache.commons.io.IOUtils;

/**
 * 
 * @author yzhu02
 *
 */
class ContentLoader {

    String readContent(String filePath, Object loadBy) throws IOException {
        InputStream inputStream = null;
        try {
            inputStream = getResourceAsStream(filePath, loadBy);
            if (inputStream == null) {
                throw new IOException("Unable to load InputStream from ${filePath}");
            }
            return IOUtils.toString(inputStream);
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    InputStream getResourceAsStream(String filePath, Object loadBy) throws IOException {
        InputStream inputStream = null;
        File file = new File(filePath);
        if (file.exists()) {
            inputStream = new FileInputStream(filePath);
        }
        if (inputStream == null) {
            inputStream = loadBy.getClass().getResourceAsStream(filePath);
        }
        if (inputStream == null && loadBy.getClass().getClassLoader() != null) {
            inputStream = loadBy.getClass().getClassLoader().getResourceAsStream(filePath);
        }
        return inputStream;
    }

}
