/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.jms;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.liverpool.bcore.helper.AgentsFileUtil;
/*     */ import java.io.BufferedReader;
/*     */ import java.io.DataInputStream;
/*     */ import java.io.File;
/*     */ import java.io.FileInputStream;
/*     */ import java.io.FileNotFoundException;
/*     */ import java.io.FileOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ public class CreateConfigJMSRule extends BusinessAbstractRule {
/*  17 */   private final Logger logger = Logger.getLogger(getClass());
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  21 */     String configPath = System.getProperty("config.path");
/*  22 */     this.logger.debug("configPath:" + configPath);
/*     */     
/*  24 */     if (StringUtils.isEmpty(System.getProperty("jms.conf"))) {
/*  25 */       System.setProperty("jms.conf", configPath + "ac-comm-jms.xml");
/*     */     }
/*     */     
/*  28 */     if (StringUtils.isEmpty(System.getProperty("agent.file"))) {
/*  29 */       System.setProperty("agent.file", configPath + "agent.cfg");
/*     */     }
/*     */     
/*  32 */     if (StringUtils.isEmpty(System.getProperty("config.filename"))) {
/*  33 */       System.setProperty("agent.file", configPath + "config.cfg");
/*     */     }
/*     */     
/*  36 */     String jmsConfigPath = System.getProperty("jms.conf", "src/main/resources/ac-comm-jms.xml");
/*     */     
/*  38 */     System.setProperty("agent.instance", "true");
/*  39 */     System.setProperty("implGsa", "files");
/*     */     
/*  41 */     List servers = AgentsFileUtil.getServerConfig();
/*     */     
/*  43 */     this.logger.debug("waitForApplicationContext...");
/*  44 */     int i = 0;
/*  45 */     while (i < servers.size()) {
/*  46 */       String tempPath = replaceConfig(jmsConfigPath, servers, i);
/*     */       
/*  48 */       if (tempPath != null)
/*  49 */         waitForApplicationContext(tempPath); 
/*  50 */       i++;
/*     */     } 
/*  52 */     this.logger.debug("BridgeAgent startup...");
/*  53 */     return null;
/*     */   }
/*     */   
/*     */   private String replaceConfig(String configPath, List servers, int i) {
/*  57 */     String newBasePath = configPath.replaceAll(".xml", i + ".xml");
/*     */     
/*  59 */     FileInputStream fstream = null;
/*  60 */     FileOutputStream fostream = null;
/*  61 */     BufferedReader br = null;
/*  62 */     DataInputStream in = null;
/*     */     
/*     */     try {
/*  65 */       File file = new File(newBasePath);
/*  66 */       if (file.exists() && !file.isDirectory()) {
/*  67 */         file.delete();
/*     */       }
/*  69 */       fstream = new FileInputStream(configPath);
/*  70 */       fostream = new FileOutputStream(newBasePath);
/*  71 */       in = new DataInputStream(fstream);
/*  72 */       br = new BufferedReader(new InputStreamReader(in));
/*  73 */     } catch (FileNotFoundException e) {
/*  74 */       this.logger.error("Error leyendo afiliaciones - e:" + e, e);
/*  75 */       return null;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     }
/*     */     finally {
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*  93 */       if (br != null) {
/*     */         try {
/*  95 */           br.close();
/*  96 */         } catch (IOException e) {
/*  97 */           this.logger.error("Error br close:" + e, e);
/*     */         } 
/*     */       }
/* 100 */       if (in != null) {
/*     */         try {
/* 102 */           in.close();
/* 103 */         } catch (IOException e) {
/* 104 */           this.logger.error("Error DataInputStream close:" + e, e);
/*     */         } 
/*     */       }
/* 107 */       if (fstream != null) {
/*     */         try {
/* 109 */           fstream.close();
/* 110 */         } catch (IOException e) {
/* 111 */           this.logger.error("Error fstream close:" + e, e);
/*     */         } 
/*     */       }
/* 114 */       if (fostream != null) {
/*     */         try {
/* 116 */           fostream.close();
/* 117 */         } catch (IOException e) {
/* 118 */           this.logger.error("Error fstream close:" + e, e);
/*     */         } 
/*     */       }
/*     */     } 
/* 122 */     return newBasePath;
/*     */   }
/*     */   
/*     */   public void waitForApplicationContext(String configPath) {
/*     */     while (true) {
/*     */       try {
/* 128 */         new FileSystemXmlApplicationContext(configPath);
/* 129 */         this.logger.debug("Exit FileSystemXmlApplicationContext..");
/*     */         break;
/* 131 */       } catch (Exception e) {
/* 132 */         if (this.logger.isDebugEnabled()) {
/* 133 */           this.logger.error("DEBUG: We have problems establishing communication... " + e, e);
/*     */         } else {
/* 135 */           this.logger.error("We have problems establishing communication... " + e);
/*     */         } 
/*     */         try {
/* 138 */           Thread.sleep(10000L);
/* 139 */         } catch (InterruptedException interruptedException) {
/* 140 */           this.logger.error("sleep: " + interruptedException, interruptedException);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\jms\CreateConfigJMSRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */