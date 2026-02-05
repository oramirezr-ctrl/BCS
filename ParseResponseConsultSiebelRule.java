/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.handlers.JsonInterpreterHandler;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.CrmResponseEicConsulta;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.log4j.Logger;
/*     */ import org.json.simple.parser.ContentHandler;
/*     */ import org.json.simple.parser.JSONParser;
/*     */ import org.json.simple.parser.ParseException;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ParseResponseConsultSiebelRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  29 */   protected Logger logger = Logger.getLogger(getClass());
/*     */   
/*     */   protected String doIt(Context context) {
/*  32 */     (new ContextAssertions(context)).optional("eicResponseMessage", Object.class);
/*     */     
/*  34 */     Object eicResponseMsg = context.get("eicResponseMessage");
/*     */     
/*  36 */     if (eicResponseMsg != null) {
/*  37 */       List eicResponses = new ArrayList();
/*     */       
/*  39 */       if (eicResponseMsg instanceof List) {
/*  40 */         eicResponses = (List)eicResponseMsg;
/*     */       } else {
/*  42 */         eicResponses.add(eicResponseMsg);
/*     */       } 
/*     */       
/*  45 */       List response = new ArrayList();
/*     */       
/*  47 */       Iterator iResponses = eicResponses.iterator();
/*     */       
/*  49 */       while (iResponses.hasNext()) {
/*  50 */         String eicResponse = new String(iResponses.next());
/*     */         try {
/*  52 */           JsonInterpreterHandler interpreterHandlerJson = new JsonInterpreterHandler();
/*     */           
/*  54 */           JSONParser jSONParser = new JSONParser();
/*     */           
/*  56 */           jSONParser.parse(eicResponse, (ContentHandler)interpreterHandlerJson);
/*     */           
/*  58 */           List lista = interpreterHandlerJson.getListaObjetos();
/*     */           
/*  60 */           Iterator iObj = lista.iterator();
/*     */           
/*  62 */           while (iObj.hasNext()) {
/*     */             
/*  64 */             Map elementos = iObj.next();
/*     */             
/*  66 */             CrmResponseEicConsulta crmResponseEicConsulta = new CrmResponseEicConsulta();
/*     */ 
/*     */             
/*  69 */             String idOferta = (String)elementos.get(Messages.get("liverpool.crm.siebel.consulta.eic.idOferta"));
/*     */             
/*  71 */             String idTratamiento = (String)elementos.get(Messages.get("liverpool.crm.siebel.consulta.eic.idTratamiento"));
/*     */             
/*  73 */             String idContacto = (String)elementos.get(Messages.get("liverpool.crm.siebel.consulta.eic.idContacto"));
/*     */             
/*  75 */             String idCampana = (String)elementos.get(Messages.get("liverpool.crm.siebel.consulta.eic.idCampaña"));
/*     */             
/*  77 */             String offerType = (String)elementos.get(Messages.get("liverpool.crm.siebel.consulta.eic.offerType"));
/*     */             
/*  79 */             if (idOferta != null && !idOferta.trim().equals("") && idTratamiento != null && 
/*  80 */               !idTratamiento.trim().equals("") && idContacto != null && 
/*  81 */               !idContacto.trim().equals("") && idCampana != null && !idCampana.trim().equals("")) {
/*  82 */               crmResponseEicConsulta.setIdOferta(idOferta);
/*  83 */               crmResponseEicConsulta.setIdTratamiento(idTratamiento);
/*  84 */               crmResponseEicConsulta.setIdContacto(idContacto);
/*  85 */               crmResponseEicConsulta.setIdCampana(idCampana);
/*  86 */               crmResponseEicConsulta.setOfferType(offerType);
/*  87 */               response.add(crmResponseEicConsulta);
/*     */             } 
/*     */ 
/*     */             
/*  91 */             String productNumber = (String)elementos.get(Messages.get("liverpool.crm.loyalty.consulta.eic.productNumber"));
/*     */             
/*  93 */             String voucherNumber = (String)elementos.get(Messages.get("liverpool.crm.loyalty.consulta.eic.voucherNumber"));
/*     */             
/*  95 */             String memberNumber = (String)elementos.get(Messages.get("liverpool.crm.loyalty.consulta.eic.memberNumber"));
/*     */             
/*  97 */             String originOrderNumber = (String)elementos.get(Messages.get("liverpool.crm.loyalty.consulta.eic.originOrderNumber"));
/*     */             
/*  99 */             String printFlag = (String)elementos.get(Messages.get("liverpool.crm.loyalty.consulta.eic.printFlag"));
/*     */             
/* 101 */             if (productNumber != null && !productNumber.trim().equals("") && voucherNumber != null && 
/* 102 */               !voucherNumber.trim().equals("") && memberNumber != null && 
/* 103 */               !memberNumber.trim().equals("") && originOrderNumber != null && 
/* 104 */               !originOrderNumber.trim().equals("")) {
/* 105 */               crmResponseEicConsulta.setProductNumber(productNumber);
/* 106 */               crmResponseEicConsulta.setVoucherNumber(voucherNumber);
/* 107 */               crmResponseEicConsulta.setMemberNumber(memberNumber);
/* 108 */               crmResponseEicConsulta.setOriginOrderNumber(originOrderNumber);
/* 109 */               crmResponseEicConsulta.setPrintFlag(printFlag);
/* 110 */               response.add(crmResponseEicConsulta);
/*     */             } 
/*     */           } 
/* 113 */         } catch (ParseException pe) {
/* 114 */           this.logger.error("Error parseando respuesta" + pe, (Throwable)pe);
/*     */         } 
/*     */       } 
/* 117 */       context.put("crmResponseEicConsulta", response);
/*     */     } 
/*     */     
/* 120 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\ParseResponseConsultSiebelRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */