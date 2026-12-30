import React from 'react';
import { motion } from 'framer-motion';
import { CATEGORIES, CategoryId } from '../data/mockData';
import { ChipSparkleIcon } from './Icons';

interface CategoryChipsProps {
  activeCategory: CategoryId;
  onSelectCategory: (id: CategoryId) => void;
}

export const CategoryChips: React.FC<CategoryChipsProps> = ({
  activeCategory,
  onSelectCategory,
}) => {
  return (
    <div
      role="group"
      aria-label="Danh mục video"
      className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-2 pr-2"
    >
      {CATEGORIES.map((category) => {
        const isActive = activeCategory === category.id;
        return (
          <motion.button
            key={category.id}
            type="button"
            whileTap={{ scale: 0.95 }}
            onClick={() => onSelectCategory(category.id)}
            aria-pressed={isActive}
            className={`relative inline-flex shrink-0 items-center gap-1 rounded-full px-3 py-[6.5px] text-[12px] leading-none transition-all duration-200 ${
              isActive
                ? 'chip-active-gradient border border-white/25 font-semibold text-white'
                : 'border border-white/[0.09] bg-white/[0.055] font-medium text-[#e2ddf0] hover:bg-white/[0.11] hover:text-white'
            }`}
          >
            {category.hasSparkle && (
              <ChipSparkleIcon
                className={`h-3.5 w-3.5 ${isActive ? 'text-white' : 'text-purple-300'}`}
              />
            )}
            <span>{category.label}</span>
          </motion.button>
        );
      })}
    </div>
  );
};
