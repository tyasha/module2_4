package servlet;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserFilterTest {

    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private FilterChain chain;

    private UserFilter userFilter;

    @BeforeEach
    void setUp() throws Exception {
        userFilter = new UserFilter();

        StringWriter responseBody = new StringWriter();
        lenient().when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
    }

    @Test
    @DisplayName("doFilter на POST без хедера User-Id: отдаёт 400 и не пускает дальше по цепочке")
    void doFilter_withoutUserIdHeader_setsBadRequest_andDoesNotContinueChain() throws Exception {
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader("User-Id")).thenReturn(null);

        userFilter.doFilter(request, response, chain);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("doFilter на POST с хедером User-Id: пускает дальше по цепочке без 400")
    void doFilter_withUserIdHeader_continuesChain() throws Exception {
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader("User-Id")).thenReturn("1");

        userFilter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @DisplayName("doFilter на GET без хедера User-Id: пропускает без проверки")
    void doFilter_getRequest_skipsHeaderCheck() throws Exception {
        when(request.getMethod()).thenReturn("GET");

        userFilter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }
}
