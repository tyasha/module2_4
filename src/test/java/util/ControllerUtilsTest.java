package util;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ControllerUtilsTest {

    @Mock
    private HttpServletRequest request;

    @Test
    @DisplayName("parseId: валидный pathInfo вида /5 возвращает id")
    void parseId_validPathInfo_returnsId() {
        when(request.getPathInfo()).thenReturn("/5");

        Integer id = ControllerUtils.parseId(request);

        Assertions.assertEquals(5, id);
    }

    @Test
    @DisplayName("parseId: pathInfo без ведущего слеша роняет первый символ и падает на некорректном числе")
    void parseId_pathInfoWithoutLeadingSlash_throwsNumberFormatException() {
        when(request.getPathInfo()).thenReturn("5");

        Assertions.assertThrows(NumberFormatException.class, () -> ControllerUtils.parseId(request));
    }
}
