/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*     */ 
/*     */ import ar.com.retailsolutions.promo.client.IAttribute;
/*     */ import ar.com.retailsolutions.promo.client.IBenefit;
/*     */ import ar.com.retailsolutions.promo.client.IResponseLine;
/*     */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ 
/*     */ 
/*     */ public class Benefit
/*     */   implements IBenefit
/*     */ {
/*     */   private String benefitType;
/*     */   private Integer order;
/*     */   private List appliedLines;
/*     */   private List attributes;
/*     */   private int appliedLinesSize;
/*     */   private IResponseLine appliedLineByPosition;
/*     */   private IResponseLine appliedLine;
/*     */   private IResponseLine lineParticipant;
/*     */   private int attributesSize;
/*     */   private IAttribute attributeValueByName;
/*     */   
/*     */   public String getBenefitType() {
/*  26 */     return this.benefitType;
/*     */   }
/*     */   
/*     */   public Integer getOrder() {
/*  30 */     return this.order;
/*     */   }
/*     */   
/*     */   public List getAppliedLines() {
/*  34 */     return this.appliedLines;
/*     */   }
/*     */   
/*     */   public int getAppliedLinesSize() {
/*  38 */     return this.appliedLines.size();
/*     */   }
/*     */   
/*     */   public IResponseLine getAppliedLineByPosition(int position) throws PromoClientException {
/*  42 */     return this.appliedLines.get(position);
/*     */   }
/*     */   
/*     */   public IResponseLine getAppliedLine(Integer sequence) throws PromoClientException {
/*  46 */     return this.appliedLine;
/*     */   }
/*     */   
/*     */   public IResponseLine getLineParticipant(int position) throws PromoClientException {
/*  50 */     return this.lineParticipant;
/*     */   }
/*     */   
/*     */   public int getAttributesSize() {
/*  54 */     return this.attributes.size();
/*     */   }
/*     */   
/*     */   public List getComboParticipantLines() {
/*  58 */     return null;
/*     */   }
/*     */   
/*     */   public int getComboParticipantLinesSize() {
/*  62 */     return 0;
/*     */   }
/*     */   
/*     */   public IResponseLine getComboParticipantLineByPosition(int position) throws PromoClientException {
/*  66 */     return null;
/*     */   }
/*     */   
/*     */   public IResponseLine getComboParticipantLine(Integer sequence) throws PromoClientException {
/*  70 */     return null;
/*     */   }
/*     */   
/*     */   public IAttribute getAttributeValueByPosition(int position) throws PromoClientException {
/*  74 */     return null;
/*     */   }
/*     */   
/*     */   public IAttribute getAttributeValueByName(String name) throws PromoClientException {
/*  78 */     IAttribute attribute = null;
/*  79 */     if (this.attributes != null && this.attributes.size() > 0) {
/*  80 */       for (int aux = 0; aux < this.attributes.size(); aux++) {
/*  81 */         Attribute attribute1 = this.attributes.get(aux);
/*  82 */         if (attribute1.getAttribute().equals(name)) {
/*  83 */           attribute = attribute1;
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     }
/*  89 */     return attribute;
/*     */   }
/*     */   
/*     */   public String getAttributeName(int position) throws PromoClientException {
/*  93 */     return null;
/*     */   }
/*     */   
/*     */   public void setBenefitType(String benefitType) {
/*  97 */     this.benefitType = benefitType;
/*     */   }
/*     */   
/*     */   public void setOrder(Integer order) {
/* 101 */     this.order = order;
/*     */   }
/*     */   
/*     */   public void setAppliedLines(List appliedLines) {
/* 105 */     this.appliedLines = appliedLines;
/*     */   }
/*     */   
/*     */   public void setAppliedLinesSize(int appliedLinesSize) {
/* 109 */     this.appliedLinesSize = appliedLinesSize;
/*     */   }
/*     */   
/*     */   public void setAppliedLineByPosition(IResponseLine appliedLineByPosition) {
/* 113 */     this.appliedLineByPosition = appliedLineByPosition;
/*     */   }
/*     */   
/*     */   public void setAppliedLine(IResponseLine appliedLine) {
/* 117 */     this.appliedLine = appliedLine;
/*     */   }
/*     */   
/*     */   public void setLineParticipant(IResponseLine lineParticipant) {
/* 121 */     this.lineParticipant = lineParticipant;
/*     */   }
/*     */   
/*     */   public void setAttributesSize(int attributesSize) {
/* 125 */     this.attributesSize = attributesSize;
/*     */   }
/*     */   
/*     */   public void setAttributeValueByName(IAttribute attributeValueByName) {
/* 129 */     this.attributeValueByName = attributeValueByName;
/*     */   }
/*     */   
/*     */   public void setAttributes(List attributes) {
/* 133 */     if (this.attributes == null) {
/* 134 */       this.attributes = new ArrayList();
/*     */     }
/* 136 */     this.attributes.addAll(attributes);
/*     */   }
/*     */   
/*     */   public List getAttributes() {
/* 140 */     return this.attributes;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\Benefit.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */