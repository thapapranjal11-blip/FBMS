package com.fms;

import com.fms.web.HomeServlet;
import com.fms.web.MatchServlet;
import com.fms.web.PlayerServlet;
import com.fms.web.StatisticsServlet;
import com.fms.web.TeamServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class WebServerMain {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();

        Context context = tomcat.addContext("", new File(".").getAbsolutePath());
        Tomcat.addServlet(context, "homeServlet", new HomeServlet());
        Tomcat.addServlet(context, "teamServlet", new TeamServlet());
        Tomcat.addServlet(context, "playerServlet", new PlayerServlet());
        Tomcat.addServlet(context, "matchServlet", new MatchServlet());
        Tomcat.addServlet(context, "statisticsServlet", new StatisticsServlet());
        context.addServletMappingDecoded("/", "homeServlet");
        context.addServletMappingDecoded("/teams", "teamServlet");
        context.addServletMappingDecoded("/players", "playerServlet");
        context.addServletMappingDecoded("/matches", "matchServlet");
        context.addServletMappingDecoded("/statistics", "statisticsServlet");

        tomcat.start();
        System.out.println("FBMS web application running at http://localhost:8080");
        tomcat.getServer().await();
    }
}
