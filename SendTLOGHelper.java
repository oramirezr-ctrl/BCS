/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.transactions.helper;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.BcMessageCreator;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.FileAccessUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.liverpool.files.AbstractFile;
/*     */ import com.synthesis.liverpool.files.FileException;
/*     */ import com.synthesis.liverpool.files.FileManager;
/*     */ import com.synthesis.liverpool.files.IFile;
/*     */ import java.io.BufferedWriter;
/*     */ import java.io.File;
/*     */ import java.io.FileInputStream;
/*     */ import java.io.FileNotFoundException;
/*     */ import java.io.FileWriter;
/*     */ import java.io.IOException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import javax.xml.parsers.DocumentBuilder;
/*     */ import javax.xml.parsers.DocumentBuilderFactory;
/*     */ import javax.xml.parsers.ParserConfigurationException;
/*     */ import org.slf4j.Logger;
/*     */ import org.slf4j.LoggerFactory;
/*     */ import org.w3c.dom.Document;
/*     */ import org.w3c.dom.Element;
/*     */ import org.w3c.dom.Node;
/*     */ import org.w3c.dom.NodeList;
/*     */ import org.xml.sax.SAXException;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class SendTLOGHelper
/*     */ {
/*  43 */   private static final Logger logger = LoggerFactory.getLogger(SendTLOGHelper.class);
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*  48 */   private static SendTLOGHelper instance = null;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean sendTlogInitialized = false;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*  58 */   private static List tlogsForAgent = new ArrayList();
/*     */ 
/*     */   
/*     */   private static String tlogDirectory;
/*     */ 
/*     */   
/*     */   private static String notSentDirectory;
/*     */ 
/*     */   
/*     */   private static String notSentPath;
/*     */   
/*     */   private static boolean errorOnSend = false;
/*     */ 
/*     */   
/*     */   private void initializeSendTLOGThread(Context context) {
/*  73 */     Thread sendingTLOG = new Thread(new Runnable() {
/*     */           public void run() {
/*  75 */             int segs = 2000;
/*     */             while (true) {
/*  77 */               if (SendTLOGHelper.tlogsForAgent.isEmpty()) {
/*     */                 
/*     */                 try {
/*  80 */                   Thread.sleep(segs);
/*  81 */                 } catch (InterruptedException e1) {
/*  82 */                   SendTLOGHelper.logger.warn("Error Sleep:" + e1, e1);
/*     */                 } 
/*     */               } else {
/*     */                 
/*  86 */                 SendTLOGHelper.AgentTLOG agentTlog = SendTLOGHelper.tlogsForAgent.get(0);
/*     */ 
/*     */                 
/*     */                 try {
/*  90 */                   FileAccessUtil.sendTlog(agentTlog.getMessageCreator());
/*     */                   
/*  92 */                   if (SendTLOGHelper.errorOnSend) {
/*  93 */                     SendTLOGHelper.logger.debug("Error al enviar tlog.");
/*     */                   }
/*     */ 
/*     */                   
/*  97 */                   SendTLOGHelper.errorOnSend = false;
/*     */ 
/*     */                   
/* 100 */                   SendTLOGHelper.tlogsForAgent.remove(0);
/*     */ 
/*     */                   
/* 103 */                   if (agentTlog != null && agentTlog.getCurrentFile() != null && agentTlog
/* 104 */                     .getRetries() > 0) {
/* 105 */                     agentTlog.getCurrentFile().delete();
/*     */                   }
/* 107 */                   SendTLOGHelper.logger.debug("RET-407 Final del try dentro");
/* 108 */                 } catch (Throwable e) {
/* 109 */                   SendTLOGHelper.logger.error("No se pudo encolar el TLOG de la transacción. Causa:" + e, e);
/* 110 */                   SendTLOGHelper.errorOnSend = true;
/* 111 */                   if (agentTlog.getRetries() == 0) {
/* 112 */                     String fileName = SendTLOGHelper.this.getTlogFileName(agentTlog.getTerminalCode());
/*     */                     
/* 114 */                     SendTLOGHelper.logger.error("Se invoca al guardado del tlog en NotSent");
/* 115 */                     SendTLOGHelper.saveNotSent(fileName, agentTlog);
/*     */                   } else {
/* 117 */                     SendTLOGHelper.logger.info("No se pudo encolar el TLOG de la transacción. Causa: AgentRetries no es igual a 0");
/*     */                     
/* 119 */                     if (e instanceof org.springframework.jms.UncategorizedJmsException) {
/* 120 */                       if (agentTlog.getRetries() == 10) {
/* 121 */                         SendTLOGHelper.logger.error("Mensaje grande? Descartamos para luego analizar: ");
/* 122 */                         SendTLOGHelper.tlogsForAgent.remove(0);
/*     */                       } 
/*     */                     } else {
/* 125 */                       SendTLOGHelper.logger.error("La excepción no  es UncategorizedJmsException");
/*     */                     } 
/*     */                   } 
/*     */ 
/*     */                   
/* 130 */                   agentTlog.incrementRetries();
/* 131 */                   SendTLOGHelper.logger.error("Se aumenta el retries del agentTlog: " + agentTlog.getRetries());
/*     */                   try {
/* 133 */                     Thread.sleep(segs);
/* 134 */                   } catch (InterruptedException e1) {
/* 135 */                     SendTLOGHelper.logger.warn("Error Sleep:" + e, e);
/*     */                   } 
/*     */                 } 
/*     */               } 
/*     */               
/* 140 */               SendTLOGHelper.logger.debug("RET - 407 final try out");
/*     */             } 
/*     */           } private final SendTLOGHelper this$0;
/*     */         });
/* 144 */     logger.debug("Iniciando el thread");
/* 145 */     sendingTLOG.start();
/* 146 */     logger.debug("Leyendo archivos pendientes");
/* 147 */     readPendingFiles(context);
/* 148 */     this.sendTlogInitialized = true;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static synchronized SendTLOGHelper getCurrent(Context context) {
/* 158 */     if (instance == null) {
/*     */       
/* 160 */       instance = new SendTLOGHelper();
/*     */ 
/*     */       
/* 163 */       if (Util.isImplGsaFiles()) {
/* 164 */         return instance;
/*     */       }
/* 166 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */       
/* 168 */       tlogDirectory = storeOptions.getTlogDirectory();
/*     */       
/* 170 */       notSentDirectory = "notSent";
/*     */       
/* 172 */       if (storeOptions != null && storeOptions.getNotSentDirectory() != null) {
/* 173 */         notSentDirectory = storeOptions.getNotSentDirectory();
/*     */       }
/*     */ 
/*     */       
/* 177 */       notSentPath = tlogDirectory + "/" + notSentDirectory + "/";
/*     */ 
/*     */       
/* 180 */       instance.initializeSendTLOGThread(context);
/*     */     } 
/* 182 */     return instance;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public synchronized void reviewPendingFiles() {
/* 189 */     if (errorOnSend && !tlogsForAgent.isEmpty()) {
/* 190 */       AgentTLOG agentTlog = tlogsForAgent.get(0);
/* 191 */       if (agentTlog.isMaxRetriesError()) {
/* 192 */         throw BcBusinessExceptionFactory.create(51210);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void readPendingFiles(Context context) {
/* 203 */     logger.debug("Leyendo archivos pendientes");
/* 204 */     AbstractFile abstractFile = FileManager.createFile(notSentPath, 4, "r", 1);
/*     */ 
/*     */     
/* 207 */     if (abstractFile.exists()) {
/* 208 */       logger.debug("Existe el directorio not sent");
/* 209 */       IFile[] listFiles = abstractFile.listFiles();
/*     */       
/* 211 */       if (listFiles == null) {
/* 212 */         logger.debug("No se pudo listar el directorio. ¿Es un directorio? ¿Tema de permisos?");
/* 213 */       } else if (listFiles.length > 0) {
/* 214 */         logger.debug("El directorio not sent contiene ficheros");
/* 215 */         for (int i = 0; i < listFiles.length; i++) {
/* 216 */           IFile currentFile = listFiles[i];
/* 217 */           if (currentFile != null) {
/* 218 */             FileInputStream fileStream = null;
/*     */             try {
/* 220 */               String fileAbsolutPath = notSentPath + currentFile.getName();
/* 221 */               logger.debug("Path directorio not sent: " + fileAbsolutPath);
/* 222 */               byte[] encoded = currentFile.read();
/* 223 */               String tlog = new String(encoded);
/*     */ 
/*     */               
/* 226 */               fileStream = new FileInputStream(currentFile.getFile());
/* 227 */               DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
/* 228 */               DocumentBuilder db = dbf.newDocumentBuilder();
/* 229 */               Document doc = db.parse(fileStream);
/* 230 */               doc.getDocumentElement().normalize();
/*     */               
/* 232 */               String terminalNumber = null;
/* 233 */               String storeNum = null;
/*     */               
/* 235 */               NodeList posLog = doc.getElementsByTagName("PosLog");
/* 236 */               for (int s = 0; s < posLog.getLength(); s++) {
/* 237 */                 Node fstNode = posLog.item(s);
/* 238 */                 if (fstNode.getNodeType() == 1) {
/* 239 */                   Element fstElmnt = (Element)fstNode;
/* 240 */                   NodeList storeCode = fstElmnt.getElementsByTagName("RetailStoreID");
/* 241 */                   Element storeElmnt = (Element)storeCode.item(0);
/* 242 */                   NodeList storeChildNode = storeElmnt.getChildNodes();
/* 243 */                   storeNum = storeChildNode.item(0).getNodeValue();
/* 244 */                   Integer store = Integer.valueOf(storeNum);
/* 245 */                   storeNum = store.toString();
/*     */                   
/* 247 */                   NodeList terminalCode = fstElmnt.getElementsByTagName("WorkstationID");
/* 248 */                   Element termElmnt = (Element)terminalCode.item(0);
/* 249 */                   NodeList termChildNode = termElmnt.getChildNodes();
/* 250 */                   terminalNumber = termChildNode.item(0).getNodeValue();
/*     */                 } 
/*     */               } 
/*     */ 
/*     */               
/* 255 */               Context ctx2 = new Context();
/*     */               
/* 257 */               if (terminalNumber != null) {
/* 258 */                 ctx2.put("terminalCode", terminalNumber);
/*     */               }
/*     */               
/* 261 */               if (storeNum != null) {
/* 262 */                 ctx2.put("storeCode", storeNum);
/*     */               }
/* 264 */               logger.debug("Enviando a guardar el tlog");
/* 265 */               saveTlog(false, tlog, ctx2, currentFile);
/*     */             }
/* 267 */             catch (ParserConfigurationException e) {
/* 268 */               logger.error("Ocurrió un error al intentar obtener TLOG: " + e, e);
/* 269 */             } catch (FileNotFoundException e) {
/* 270 */               logger.error("Ocurrió un error al intentar obtener TLOG: " + e, e);
/* 271 */             } catch (SAXException e) {
/* 272 */               logger.error("Ocurrió un error al intentar obtener TLOG: " + e, e);
/* 273 */             } catch (IOException e) {
/* 274 */               logger.error("Ocurrió un error al intentar obtener TLOG: " + e, e);
/* 275 */             } catch (FileException e) {
/* 276 */               logger.error("Ocurrió un error al intentar leer el archivo o directorio, el archivo ha sido movido o no tengo permisos para leerlo: " + e, (Throwable)e);
/* 277 */             } catch (Throwable e) {
/* 278 */               logger.error("RuntimeException excepción no manejada: " + e, e);
/*     */             } finally {
/* 280 */               if (fileStream != null) {
/*     */                 try {
/* 282 */                   fileStream.close();
/* 283 */                 } catch (IOException e) {
/* 284 */                   logger.error("Error cerrando archivo.", e);
/*     */                 } 
/*     */               }
/*     */             } 
/*     */           } else {
/* 289 */             logger.debug("Archivo vacio");
/*     */           } 
/*     */         } 
/*     */       } else {
/* 293 */         logger.debug("No hay archivos en el directorio");
/*     */       } 
/*     */     } else {
/* 296 */       logger.debug("El directorio no existe");
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void saveNotSent(String fileName, AgentTLOG agentTlog) {
/* 308 */     BufferedWriter out = null;
/*     */     
/* 310 */     String tlog = null;
/*     */     
/*     */     try {
/* 313 */       tlog = agentTlog.getMessageCreator().getTlog();
/*     */       
/* 315 */       File tlogNotSentDirectory = new File(notSentPath);
/* 316 */       logger.debug("Directorio notSent: " + tlogNotSentDirectory.getAbsolutePath());
/* 317 */       if (!tlogNotSentDirectory.exists()) {
/* 318 */         tlogNotSentDirectory.mkdir();
/*     */       }
/*     */       
/* 321 */       out = new BufferedWriter(new FileWriter(notSentPath + fileName));
/* 322 */       out.write(tlog);
/* 323 */       out.flush();
/*     */       
/* 325 */       AbstractFile abstractFile = FileManager.createFile(notSentPath + fileName, 4, "r", -1);
/*     */       
/* 327 */       agentTlog.setCurrentFile((IFile)abstractFile);
/* 328 */       logger.debug("Se almaceno el tlog en el AgentTlog.setCurrentFile()");
/* 329 */     } catch (Exception e) {
/* 330 */       logger.error("Error creando dir notSent" + notSentPath);
/* 331 */       if (tlog != null) {
/*     */         try {
/* 333 */           out = new BufferedWriter(new FileWriter(fileName));
/* 334 */           out.write(tlog);
/* 335 */           out.flush();
/* 336 */         } catch (IOException ex) {
/* 337 */           logger.error("Error escribiendo archivo");
/*     */         } 
/*     */       } else {
/*     */         
/* 341 */         logger.error("El tlog es nulo");
/*     */       } 
/*     */     } finally {
/*     */       
/* 345 */       if (out != null) {
/*     */         try {
/* 347 */           out.close();
/* 348 */         } catch (IOException e) {
/* 349 */           logger.error("Error cerrando archivo");
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String getTlogFileName(String terminalCode) {
/* 363 */     String fileName = String.valueOf(System.currentTimeMillis());
/* 364 */     String termCode = "";
/*     */     
/* 366 */     if (terminalCode != null) {
/* 367 */       termCode = terminalCode + "-";
/*     */     }
/*     */     
/* 370 */     return termCode + fileName + ".xml";
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public synchronized void saveTlog(boolean firstTime, String tlog, Context context, IFile currentFile) {
/* 380 */     BcMessageCreator bcMessage = new BcMessageCreator(context, tlog);
/* 381 */     String terminalCode = (String)context.get("terminalCode");
/*     */     
/* 383 */     int retries = 0;
/* 384 */     if (!firstTime) {
/* 385 */       retries = 1;
/*     */     }
/* 387 */     tlogsForAgent.add(new AgentTLOG(bcMessage, currentFile, terminalCode, retries));
/*     */   }
/*     */   
/*     */   public boolean isSendTlogInitialized() {
/* 391 */     return this.sendTlogInitialized;
/*     */   }
/*     */   
/*     */   public void setSendTlogInitialized(boolean sendTlogInitialized) {
/* 395 */     this.sendTlogInitialized = sendTlogInitialized;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public class AgentTLOG
/*     */   {
/*     */     private String terminalCode;
/*     */ 
/*     */ 
/*     */     
/* 408 */     private int retries = 0;
/*     */     
/*     */     private BcMessageCreator messageCreator;
/*     */     
/*     */     private IFile currentFile;
/*     */     
/*     */     private static final int MAX_RETRY_ERROR = 2;
/*     */     
/*     */     private final SendTLOGHelper this$0;
/*     */     
/*     */     public AgentTLOG(BcMessageCreator messageCreator, IFile currentFile, String terminalCode, int retries) {
/* 419 */       this.retries = retries;
/* 420 */       this.messageCreator = messageCreator;
/* 421 */       setCurrentFile(currentFile);
/* 422 */       this.terminalCode = terminalCode;
/*     */     }
/*     */     
/*     */     public BcMessageCreator getMessageCreator() {
/* 426 */       return this.messageCreator;
/*     */     }
/*     */     
/*     */     public void setMessageCreator(BcMessageCreator messageCreator) {
/* 430 */       this.messageCreator = messageCreator;
/*     */     }
/*     */     
/*     */     public String getTerminalCode() {
/* 434 */       return this.terminalCode;
/*     */     }
/*     */     
/*     */     public void setTerminalCode(String terminalCode) {
/* 438 */       this.terminalCode = terminalCode;
/*     */     }
/*     */     
/*     */     public IFile getCurrentFile() {
/* 442 */       return this.currentFile;
/*     */     }
/*     */     
/*     */     public void setCurrentFile(IFile currentFile) {
/* 446 */       this.currentFile = currentFile;
/*     */     }
/*     */     
/*     */     public int getRetries() {
/* 450 */       return this.retries;
/*     */     }
/*     */     
/*     */     public void setRetries(int retries) {
/* 454 */       this.retries = retries;
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public void incrementRetries() {
/* 461 */       if (this.retries < Integer.MAX_VALUE) {
/* 462 */         this.retries++;
/*     */       }
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public boolean isMaxRetriesError() {
/* 472 */       if (this.retries > 2) {
/* 473 */         return true;
/*     */       }
/* 475 */       return false;
/*     */     }
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\transactions\helper\SendTLOGHelper.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */