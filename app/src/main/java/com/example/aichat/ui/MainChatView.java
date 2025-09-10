package com.example.aichat.ui;

import com.example.aichat.ai.BedrockResponse;
import com.example.aichat.ai.BedrockService;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Route("")
@PageTitle("Chat | AI Chat")
@PermitAll
public class MainChatView extends VerticalLayout {

    private final BedrockService bedrockService;
    private final VerticalLayout chatMessages;
    private final TextField messageInput;
    private String sessionId;

    private final Parser markdownParser;
    private final HtmlRenderer htmlRenderer;

    public MainChatView(BedrockService bedrockService) {
        this.bedrockService = bedrockService;

        // Initialize Markdown parser and renderer
        this.markdownParser = Parser.builder().build();
        this.htmlRenderer = HtmlRenderer.builder().build();

        // Initialize components before they are used in listeners
        chatMessages = new VerticalLayout();
        messageInput = new TextField();

        setSizeFull();
        setSpacing(false);

        // Header with buttons
        Button newChatButton = new Button("＋新しいチャット", e -> {
            chatMessages.removeAll();
            this.sessionId = null;
        });
        Button logoutButton = new Button("ログアウト", e -> logout());
        HorizontalLayout header = new HorizontalLayout(newChatButton, logoutButton);
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.END);

        // Chat messages area
        chatMessages.setWidthFull();
        chatMessages.setSpacing(false);
        chatMessages.getStyle().set("overflow-y", "auto");

        // Input area
        messageInput.setPlaceholder("Enter your message...");
        messageInput.setWidthFull();

        Button sendButton = new Button("Send", e -> sendMessage());
        sendButton.addClickShortcut(Key.ENTER);

        HorizontalLayout inputLayout = new HorizontalLayout(messageInput, sendButton);
        inputLayout.setWidthFull();

        add(header, chatMessages, inputLayout);
        expand(chatMessages);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        // Inject CSS for chat bubbles after the UI is attached
        String styles = ".message-bubble {"
                + "    border-radius: 1em;"
                + "    padding: 0.5em 1em;"
                + "    margin: 0.5em;"
                + "    max-width: 70%;"
                + "    display: inline-block;"
                + "    word-wrap: break-word;"
                + "}"
                + ".user-message {"
                + "    background-color: #1E88E5;"
                + "    color: white;"
                + "}"
                + ".ai-message {"
                + "    background-color: #E0E0E0;"
                + "    color: black;"
                + "}";

        attachEvent.getUI().getElement().executeJs("const style = document.createElement('style'); style.textContent = $0; document.head.appendChild(style);", styles);
    }

    private void sendMessage() {
        String userMessage = messageInput.getValue();
        if (userMessage.isBlank()) return;

        addMessage(userMessage, true);
        messageInput.clear();

        // Get AI response and update session
        BedrockResponse response = bedrockService.retrieveAndGenerate(userMessage, this.sessionId);
        this.sessionId = response.sessionId();
        if (response.outputText() != null && !response.outputText().isBlank()){
            addMessage(response.outputText(), false);
        }
    }

    private void addMessage(String text, boolean isUser) {
        Div bubble = new Div();
        // Parse Markdown to HTML
        Node document = markdownParser.parse(text);
        String html = htmlRenderer.render(document);
        bubble.getElement().setProperty("innerHTML", html);
        bubble.setClassName("message-bubble");

        HorizontalLayout row = new HorizontalLayout(bubble);
        row.setWidthFull();

        if (isUser) {
            bubble.addClassName("user-message");
            row.setJustifyContentMode(JustifyContentMode.END);
        } else {
            bubble.addClassName("ai-message");
            row.setJustifyContentMode(JustifyContentMode.START);
        }

        chatMessages.add(row);
        // Scroll to the bottom
        bubble.getElement().executeJs("this.scrollIntoView();");
    }

    private void logout() {
        SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();
        logoutHandler.logout(com.vaadin.flow.server.VaadinServletRequest.getCurrent().getHttpServletRequest(), null, null);
        SecurityContextHolder.clearContext();
        getUI().ifPresent(ui -> ui.getPage().setLocation("/login"));
    }
}