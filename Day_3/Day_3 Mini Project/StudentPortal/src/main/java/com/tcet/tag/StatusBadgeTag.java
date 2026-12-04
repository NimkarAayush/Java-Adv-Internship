package com.tcet.tag;

import java.io.IOException;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

public class StatusBadgeTag extends SimpleTagSupport {
    private String status;

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public void doTag() throws JspException, IOException {
        JspWriter out = getJspContext().getOut();
        String bgColor = "#6c757d";
        String label = (status == null || status.isEmpty()) ? "PENDING" : status;

        switch (label.toUpperCase()) {
            case "DISTINCTION":
                bgColor = "#198754";
                break;
            case "FIRST CLASS":
            case "PASS":
                bgColor = "#0d6efd";
                break;
            case "FAIL":
                bgColor = "#dc3545";
                break;
        }

        out.write("<span style='background-color:" + bgColor +
                  "; color:white; padding:4px 10px; border-radius:12px; font-size:12px; font-weight:bold;'>"
                  + label + "</span>");
    }
}