package com.javarush.quest;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class GameServletTest {

    private GameServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @Before
    public void setUp() {
        servlet = new GameServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher("/game.jsp")).thenReturn(dispatcher);
    }

    @Test
    public void testDoGet_NewGame() throws Exception {
        when(session.getAttribute("step")).thenReturn(null);
        when(session.getAttribute("attempts")).thenReturn(null);

        servlet.doGet(request, response);

        verify(session).setAttribute(eq("step"), eq(GameStep.START));
        verify(session).setAttribute(eq("attempts"), eq(1));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void testDoPost_StartAccept() throws Exception {
        when(session.getAttribute("step")).thenReturn(GameStep.START);
        when(request.getParameter("answer")).thenReturn("accept");

        servlet.doPost(request, response);

        ArgumentCaptor<GameStep> stepCaptor = ArgumentCaptor.forClass(GameStep.class);
        verify(session).setAttribute(eq("step"), stepCaptor.capture());
        assertEquals(GameStep.BRIDGE, stepCaptor.getValue());
        verify(response).sendRedirect(anyString());
    }

    @Test
    public void testDoPost_StartDecline() throws Exception {
        when(session.getAttribute("step")).thenReturn(GameStep.START);
        when(request.getParameter("answer")).thenReturn("decline");

        servlet.doPost(request, response);

        ArgumentCaptor<GameStep> stepCaptor = ArgumentCaptor.forClass(GameStep.class);
        verify(session).setAttribute(eq("step"), stepCaptor.capture());
        assertEquals(GameStep.LOSE_DECLINE, stepCaptor.getValue());
        verify(response).sendRedirect(anyString());
    }

    @Test
    public void testDoPost_IdentityTruth() throws Exception {
        when(session.getAttribute("step")).thenReturn(GameStep.IDENTITY);
        when(request.getParameter("answer")).thenReturn("truth");

        servlet.doPost(request, response);

        ArgumentCaptor<GameStep> stepCaptor = ArgumentCaptor.forClass(GameStep.class);
        verify(session).setAttribute(eq("step"), stepCaptor.capture());
        assertEquals(GameStep.WIN, stepCaptor.getValue());
        verify(response).sendRedirect(anyString());
    }

    @Test
    public void testDoPost_IdentityLie() throws Exception {
        when(session.getAttribute("step")).thenReturn(GameStep.IDENTITY);
        when(request.getParameter("answer")).thenReturn("lie");

        servlet.doPost(request, response);

        ArgumentCaptor<GameStep> stepCaptor = ArgumentCaptor.forClass(GameStep.class);
        verify(session).setAttribute(eq("step"), stepCaptor.capture());
        assertEquals(GameStep.LOSE_LIE, stepCaptor.getValue());
        verify(response).sendRedirect(anyString());
    }
}
