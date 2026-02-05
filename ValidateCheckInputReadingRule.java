/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataListRequiredException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.slf4j.Logger;
/*     */ import org.slf4j.LoggerFactory;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCheckInputReadingRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  31 */   private static Logger logger = LoggerFactory.getLogger(ValidateCheckInputReadingRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  34 */     validateCheckInputReading(context);
/*  35 */     validateTypeFillCheck(context);
/*  36 */     validaCheckAccount(context);
/*  37 */     return null;
/*     */   }
/*     */   
/*     */   private void validaCheckAccount(Context context) {
/*  41 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*  42 */     String checkAccount = (String)context.get("checkAccountNumber");
/*  43 */     EntryMethodData checkEntry = (EntryMethodData)context.get("checkEntryMethod");
/*  44 */     String checkTypeReading = (String)context.get("checkTypeOfReading");
/*     */     
/*  46 */     if (checkAccount == null) {
/*  47 */       List activeDevice = new ArrayList();
/*  48 */       if (checkTypeReading.equalsIgnoreCase("1")) {
/*  49 */         activeDevice.add(EntryMethodData.KYD.toString());
/*     */       } else {
/*  51 */         activeDevice.add(EntryMethodData.MICR.toString());
/*     */       } 
/*     */       
/*  54 */       List fieldRequests = new ArrayList();
/*  55 */       FieldLiverpoolRequest fr = new FieldLiverpoolRequest("checkAccountNumber", "alphanumeric", "", "checkAccountTitle");
/*     */ 
/*     */       
/*  58 */       fr.putAdditionalInformation("activeDevice", activeDevice);
/*  59 */       fieldRequests.add(fr);
/*     */       
/*  61 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */ 
/*     */     
/*  65 */     if (checkEntry != null && EntryMethodData.MICR.is(checkEntry)) {
/*     */       
/*  67 */       checkAccount = (String)context.get("checkAccountNumber");
/*     */       
/*  69 */       if (checkAccount.length() < 34) {
/*  70 */         throw BcBusinessExceptionFactory.create(11260);
/*     */       }
/*  72 */       checkAccount = Util.leaveJustNumbers((String)context.get("checkAccountNumber"));
/*     */     } else {
/*  74 */       context.put("checkEntryMethod", EntryMethodData.KYD);
/*     */     } 
/*     */     
/*  77 */     if (checkAccount.length() != 31) {
/*  78 */       throw BcBusinessExceptionFactory.create(11260);
/*     */     }
/*     */     
/*  81 */     if (!StringUtils.isNumeric(checkAccount)) {
/*  82 */       throw BcBusinessExceptionFactory.create(11260);
/*     */     }
/*     */ 
/*     */     
/*  86 */     if (!Util.validCheckAccount(checkAccount)) {
/*  87 */       logger.debug("Lanzar exepcion digito verificador invalido en valifatecheckinputreadingrule");
/*  88 */       throw BcBusinessExceptionFactory.create(11019);
/*     */     } 
/*     */     
/*  91 */     String bankCode = checkAccount.substring(10, 13);
/*  92 */     context.put("checkBank", bankCode);
/*  93 */     context.put("checkAccountNumber", checkAccount);
/*     */     
/*  95 */     Integer group = getGroupCheck(checkAccount, slo);
/*     */     
/*  97 */     if (group != null) {
/*  98 */       context.put("checkGroup", group);
/*     */     } else {
/* 100 */       context.put("checkGroup", new Integer(0));
/* 101 */       context.put("checkSupportPrint", "00");
/* 102 */       List warningList = new ArrayList();
/* 103 */       if (context.get("warningList") != null) {
/* 104 */         warningList = (List)context.get("warningList");
/*     */       }
/* 106 */       Warning warning = new Warning();
/* 107 */       warning.setMessage(Messages.get("warning.used.check"));
/* 108 */       warningList.add(warning);
/* 109 */       context.put("warningList", warningList);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateTypeFillCheck(Context context) {
/*     */     try {
/* 116 */       (new ContextAssertions(context)).mandatory("checkTypeOfWriting", String.class);
/* 117 */     } catch (Exception e) {
/* 118 */       ArrayList req = generateOptionsTypeFillCheck();
/* 119 */       throw new BcAdditionalDataListRequiredException(req, new FieldLiverpoolRequest("checkTypeOfWriting", "alphanumeric", "checkTypeOfWriting", "labelTitleCheckReading"));
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 125 */     String typeWriting = (String)context.get("checkTypeOfWriting");
/* 126 */     if (typeWriting.equalsIgnoreCase("0")) {
/* 127 */       context.put("checkTypeOfWriting", "00");
/*     */     } else {
/* 129 */       context.put("checkTypeOfWriting", "10");
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateCheckInputReading(Context context) {
/*     */     try {
/* 136 */       (new ContextAssertions(context)).mandatory("checkTypeOfReading", String.class);
/* 137 */     } catch (Exception e) {
/* 138 */       ArrayList req = generateOptionsInputCheck();
/* 139 */       throw new BcAdditionalDataListRequiredException(req, new FieldLiverpoolRequest("checkTypeOfReading", "alphanumeric", "checkTypeOfReading", "labelTitleCheckReading"));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private ArrayList generateOptionsInputCheck() {
/* 147 */     ArrayList list = new ArrayList();
/* 148 */     list.add(Messages.get("check.input.1"));
/* 149 */     list.add(Messages.get("check.input.2"));
/* 150 */     return list;
/*     */   }
/*     */   
/*     */   private ArrayList generateOptionsTypeFillCheck() {
/* 154 */     ArrayList list = new ArrayList();
/* 155 */     list.add(Messages.get("check.fill.1"));
/* 156 */     list.add(Messages.get("check.fill.2"));
/* 157 */     return list;
/*     */   }
/*     */   
/*     */   private Integer getGroupCheck(String account, StoreLiverpoolOptions slo) {
/* 161 */     Integer group = null;
/*     */     
/* 163 */     String tiposCheques = slo.getTiposCheque();
/* 164 */     if (StringUtils.isBlank(tiposCheques)) {
/* 165 */       return group;
/*     */     }
/*     */     
/* 168 */     String[] tipos = tiposCheques.split(";");
/*     */     
/* 170 */     if (tipos != null && tipos.length > 0) {
/*     */       
/* 172 */       String numBanco = account.substring(9, 12);
/*     */       
/* 174 */       for (int i = 0; i < tipos.length; i++) {
/* 175 */         String tipo = tipos[i];
/* 176 */         String[] tip = tipo.split(",");
/* 177 */         if (numBanco.equalsIgnoreCase(tip[1])) {
/* 178 */           group = new Integer(tip[2]);
/* 179 */           logger.debug("Franqueo cheque:: Banco: " + tip[0]);
/* 180 */           logger.debug("Franqueo cheque:: Grupo: " + tip[2]);
/* 181 */           logger.debug("Franqueo cheque:: Valor: " + tip[1]);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 186 */     return group;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCheckInputReadingRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */